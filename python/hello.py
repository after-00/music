from __future__ import annotations

import logging
import os
import re
import subprocess
import uuid
import json
import hashlib
from dataclasses import dataclass
from pathlib import Path
from typing import Dict, Iterable, List, Optional

from basic_pitch import ICASSP_2022_MODEL_PATH
from basic_pitch.inference import predict_and_save


LOGGER = logging.getLogger(__name__)

BASE_DIR = Path(__file__).resolve().parent
RUNTIME_DIR = BASE_DIR / "runtime"
UPLOAD_DIR = RUNTIME_DIR / "uploads"
JOBS_DIR = RUNTIME_DIR / "jobs"

UVR_MODEL_DIR = Path(os.getenv("UVR_MODEL_DIR", r"D:\UVR\models"))
UVR_MODEL_NAME = os.getenv("UVR_MODEL_NAME", "Kim_Inst.onnx")
MUSESCORE_PATH = Path(os.getenv("MUSESCORE_PATH", r"D:\bin\MuseScore4.exe"))
BASIC_PITCH_MODEL_PATH = Path(
    os.getenv("BASIC_PITCH_MODEL_PATH", str(ICASSP_2022_MODEL_PATH))
)

ALLOWED_AUDIO_EXTENSIONS = {
    ".mp3",
    ".wav",
    ".flac",
    ".m4a",
    ".ogg",
    ".aac",
    ".wma",
}

PREFERRED_STEM_KEYWORDS = (
    "instrumental",
    "inst",
    "other",
    "no_vocals",
    "music",
    "accompaniment",
)
LOCAL_MODEL_PREFERENCE = (
    "Kim_Inst.onnx",
    "kuielab_a_other.onnx",
    "kuielab_b_other.onnx",
)


@dataclass
class JobWorkspace:
    job_id: str
    root_dir: Path
    upload_dir: Path
    separated_dir: Path
    midi_dir: Path
    score_dir: Path


@dataclass
class SeparatedStems:
    instrumental: Optional[Path]
    vocals: Optional[Path]
    all_files: List[Path]


def say_hello() -> str:
    return "Audio-to-score service is ready."


def ensure_runtime_directories() -> None:
    for path in (RUNTIME_DIR, UPLOAD_DIR, JOBS_DIR):
        path.mkdir(parents=True, exist_ok=True)


def is_supported_audio_file(filename: str) -> bool:
    return Path(filename).suffix.lower() in ALLOWED_AUDIO_EXTENSIONS


def create_job_workspace() -> JobWorkspace:
    ensure_runtime_directories()
    job_id = uuid.uuid4().hex
    root_dir = JOBS_DIR / job_id
    workspace = JobWorkspace(
        job_id=job_id,
        root_dir=root_dir,
        upload_dir=root_dir / "upload",
        separated_dir=root_dir / "separated",
        midi_dir=root_dir / "midi",
        score_dir=root_dir / "score",
    )
    for path in (
        workspace.root_dir,
        workspace.upload_dir,
        workspace.separated_dir,
        workspace.midi_dir,
        workspace.score_dir,
    ):
        path.mkdir(parents=True, exist_ok=True)
    return workspace


def list_local_uvr_model_files(model_dir: Path) -> List[Path]:
    if not model_dir.exists():
        return []

    return sorted(
        path
        for path in model_dir.iterdir()
        if path.is_file() and path.suffix.lower() in {".onnx", ".pth", ".ckpt", ".yaml"}
    )


def resolve_uvr_model_name(model_dir: Path) -> str:
    local_model_names = {path.name for path in list_local_uvr_model_files(model_dir)}

    if UVR_MODEL_NAME in local_model_names:
        return UVR_MODEL_NAME

    for candidate in LOCAL_MODEL_PREFERENCE:
        if candidate in local_model_names:
            return candidate

    if local_model_names:
        return sorted(local_model_names)[0]

    raise RuntimeError(f"No local UVR model files found in: {model_dir}")


def get_model_hash_like_audio_separator(model_path: Path) -> str:
    with model_path.open("rb") as handle:
        try:
            handle.seek(-10000 * 1024, 2)
        except OSError:
            handle.seek(0)
        return hashlib.md5(handle.read()).hexdigest()


def infer_primary_stem_from_model_name(model_name: str) -> str:
    lower_name = model_name.lower()
    if "vocal" in lower_name:
        return "Vocals"
    if "bass" in lower_name:
        return "Bass"
    if "drum" in lower_name:
        return "Drums"
    if "other" in lower_name:
        return "Other"
    return "Instrumental"


def infer_local_mdx_model_data(model_path: Path) -> dict | None:
    model_name = model_path.name.lower()
    primary_stem = infer_primary_stem_from_model_name(model_path.name)

    if model_path.suffix.lower() != ".onnx":
        return None

    if model_name.startswith("kim_"):
        return {
            "compensate": 1.035,
            "mdx_dim_f_set": 3072,
            "mdx_dim_t_set": 8,
            "mdx_n_fft_scale_set": 7680,
            "primary_stem": primary_stem,
        }

    if model_name.startswith("kuielab_a_vocals"):
        return {
            "compensate": 1.035,
            "mdx_dim_f_set": 2048,
            "mdx_dim_t_set": 9,
            "mdx_n_fft_scale_set": 6144,
            "primary_stem": primary_stem,
        }

    if model_name.startswith("kuielab_") and "drums" in model_name:
        return {
            "compensate": 1.035,
            "mdx_dim_f_set": 2048,
            "mdx_dim_t_set": 7,
            "mdx_n_fft_scale_set": 4096,
            "primary_stem": primary_stem,
        }

    if model_name.startswith("kuielab_"):
        return {
            "compensate": 1.035,
            "mdx_dim_f_set": 2048,
            "mdx_dim_t_set": 8,
            "mdx_n_fft_scale_set": 6144,
            "primary_stem": primary_stem,
        }

    if "kara" in model_name:
        return {
            "compensate": 1.035,
            "mdx_dim_f_set": 2048,
            "mdx_dim_t_set": 8,
            "mdx_n_fft_scale_set": 6144,
            "primary_stem": "Instrumental",
            "is_karaoke": True,
        }

    return None


def build_local_download_checks(model_dir: Path) -> dict:
    mdx_download_list = {}
    vr_download_list = {}

    for model_path in list_local_uvr_model_files(model_dir):
        model_name = model_path.name
        friendly_name = model_path.stem.replace("_", " ").replace("-", " ").strip()

        if model_path.suffix.lower() == ".onnx":
            mdx_download_list[f"MDX-Net Model: {friendly_name}"] = model_name
        elif model_path.suffix.lower() == ".pth":
            vr_download_list[f"VR Arch Model: {friendly_name}"] = model_name

    return {
        "vr_download_list": vr_download_list,
        "mdx_download_list": mdx_download_list,
        "mdx_download_vip_list": {},
        "demucs_download_list": {},
        "mdx23_download_list": {},
        "mdx23c_download_list": {},
        "mdx23c_download_vip_list": {},
        "roformer_download_list": {},
    }


def build_local_mdx_model_data(model_dir: Path) -> dict:
    mdx_model_data = {}

    for model_path in list_local_uvr_model_files(model_dir):
        model_data = infer_local_mdx_model_data(model_path)
        if model_data is None:
            continue
        mdx_model_data[get_model_hash_like_audio_separator(model_path)] = model_data

    return mdx_model_data


def write_json_if_changed(file_path: Path, payload: dict) -> None:
    serialized = json.dumps(payload, ensure_ascii=False, indent=2, sort_keys=True)
    if file_path.exists() and file_path.read_text(encoding="utf-8") == serialized:
        return
    file_path.write_text(serialized, encoding="utf-8")


def ensure_local_uvr_metadata(model_dir: Path) -> None:
    model_dir.mkdir(parents=True, exist_ok=True)

    download_checks = build_local_download_checks(model_dir)
    mdx_model_data = build_local_mdx_model_data(model_dir)
    selected_model_name = resolve_uvr_model_name(model_dir)
    selected_model_path = model_dir / selected_model_name

    if not download_checks["mdx_download_list"] and not download_checks["vr_download_list"]:
        raise RuntimeError(f"No usable local UVR model files found in: {model_dir}")

    if selected_model_path.suffix.lower() == ".onnx":
        selected_model_hash = get_model_hash_like_audio_separator(selected_model_path)
        if selected_model_hash not in mdx_model_data:
            raise RuntimeError(
                "Offline UVR metadata is missing for the selected local model: "
                f"{selected_model_name}"
            )

    write_json_if_changed(model_dir / "download_checks.json", download_checks)
    write_json_if_changed(model_dir / "mdx_model_data.json", mdx_model_data)
    write_json_if_changed(model_dir / "vr_model_data.json", {})


def safe_score_name(name: str | None, fallback: str = "score") -> str:
    raw_name = (name or "").strip()
    sanitized = re.sub(r"[^\w\u4e00-\u9fff-]+", "_", raw_name)
    sanitized = sanitized.strip("._")
    return sanitized or fallback


def run_audio_to_score_pipeline(
    source_path: Path, score_title: str, workspace: JobWorkspace
) -> Dict[str, Path | None]:
    separated_stems = separate_audio_with_uvr(source_path, workspace.separated_dir)
    midi_source_path = separated_stems.instrumental or separated_stems.vocals

    if midi_source_path is None:
        raise RuntimeError("UVR separation did not produce a usable vocals or instrumental file.")

    midi_path, note_events_path = transcribe_with_basic_pitch(
        midi_source_path,
        workspace.midi_dir,
    )
    score_files = render_score_with_musescore(
        midi_path=midi_path,
        output_dir=workspace.score_dir,
        score_title=score_title,
    )
    return {
        "source_audio": source_path,
        "separated_instrumental": separated_stems.instrumental,
        "separated_vocals": separated_stems.vocals,
        "midi": midi_path,
        "note_events": note_events_path,
        **score_files,
    }


def separate_audio_with_uvr(source_path: Path, output_dir: Path) -> SeparatedStems:
    try:
        from audio_separator.separator import Separator
    except ImportError as exc:
        raise RuntimeError(
            "audio-separator is not installed. Install it before running the UVR step."
        ) from exc

    if not UVR_MODEL_DIR.exists():
        raise RuntimeError(f"UVR model directory does not exist: {UVR_MODEL_DIR}")

    ensure_local_uvr_metadata(UVR_MODEL_DIR)
    model_name = resolve_uvr_model_name(UVR_MODEL_DIR)

    separator = Separator(
        log_level=logging.INFO,
        model_file_dir=str(UVR_MODEL_DIR),
        output_dir=str(output_dir),
        output_format="WAV",
    )
    separator.load_model(model_filename=model_name)

    LOGGER.info("Running UVR separation for %s with local model %s", source_path, model_name)
    output_files = separator.separate(str(source_path)) or []
    stems = collect_separated_stems(output_files, output_dir)

    if not stems.all_files:
        raise RuntimeError("UVR separation succeeded but no usable stem file was produced.")

    return stems


def collect_separated_stems(output_files: Iterable[str], output_dir: Path) -> SeparatedStems:
    candidates: List[Path] = []
    for item in output_files:
        path = Path(item)
        if not path.is_absolute():
            path = output_dir / path
        if path.is_file():
            candidates.append(path)

    if not candidates:
        candidates = sorted(path for path in output_dir.glob("*") if path.is_file())

    if not candidates:
        return SeparatedStems(instrumental=None, vocals=None, all_files=[])

    instrumental = find_stem_by_keywords(
        candidates,
        ("instrumental", "inst", "other", "no_vocals", "music", "accompaniment"),
    )
    vocals = find_stem_by_keywords(
        candidates,
        ("vocals", "vocal", "voice"),
    )

    if instrumental is None and len(candidates) == 2:
        instrumental = next((path for path in candidates if path != vocals), None)
    if vocals is None and len(candidates) == 2:
        vocals = next((path for path in candidates if path != instrumental), None)
    if instrumental is None:
        instrumental = candidates[0]

    return SeparatedStems(
        instrumental=instrumental,
        vocals=vocals,
        all_files=sorted(candidates),
    )


def find_stem_by_keywords(candidates: Iterable[Path], keywords: Iterable[str]) -> Optional[Path]:
    keyword_list = tuple(keywords)

    def priority(path: Path) -> tuple[int, str]:
        name = path.stem.lower()
        for index, keyword in enumerate(keyword_list):
            if keyword in name:
                return (index, name)
        return (len(keyword_list) + 1, name)

    matched_candidates = [path for path in candidates if any(keyword in path.stem.lower() for keyword in keyword_list)]
    if not matched_candidates:
        return None
    return sorted(matched_candidates, key=priority)[0]


def transcribe_with_basic_pitch(audio_path: Path, output_dir: Path) -> tuple[Path, Path]:
    LOGGER.info("Running Basic Pitch transcription for %s", audio_path)
    predict_and_save(
        [str(audio_path)],
        str(output_dir),
        save_midi=True,
        sonify_midi=False,
        save_model_outputs=False,
        save_notes=True,
        model_or_model_path=str(BASIC_PITCH_MODEL_PATH),
    )

    midi_files = sorted(output_dir.glob("*.mid"))
    note_event_files = sorted(output_dir.glob("*.csv"))

    if not midi_files:
        raise RuntimeError("Basic Pitch did not generate a MIDI file.")
    if not note_event_files:
        raise RuntimeError("Basic Pitch did not generate note event data.")

    return midi_files[0], note_event_files[0]


def render_score_with_musescore(
    midi_path: Path, output_dir: Path, score_title: str
) -> Dict[str, Path]:
    if not MUSESCORE_PATH.exists():
        raise RuntimeError(f"MuseScore executable does not exist: {MUSESCORE_PATH}")

    safe_name = safe_score_name(score_title, fallback=midi_path.stem)
    mscz_path = output_dir / f"{safe_name}.mscz"
    pdf_path = output_dir / f"{safe_name}.pdf"
    musicxml_path = output_dir / f"{safe_name}.musicxml"

    for export_path in (mscz_path, pdf_path, musicxml_path):
        export_with_musescore(midi_path, export_path)

    return {
        "score_mscz": mscz_path,
        "score_pdf": pdf_path,
        "score_musicxml": musicxml_path,
    }


def export_with_musescore(input_path: Path, output_path: Path) -> None:
    LOGGER.info("Running MuseScore export to %s", output_path)
    result = subprocess.run(
        [str(MUSESCORE_PATH), str(input_path), "-o", str(output_path)],
        capture_output=True,
        text=True,
        check=False,
    )
    if result.returncode != 0:
        error_output = (result.stderr or result.stdout or "").strip()
        raise RuntimeError(f"MuseScore export failed: {error_output or 'unknown error'}")
    if not output_path.exists():
        raise RuntimeError(f"MuseScore finished without creating: {output_path}")


if __name__ == "__main__":
    print(say_hello())
