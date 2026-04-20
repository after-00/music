from __future__ import annotations

import logging
from pathlib import Path

from flask import Flask, jsonify, request, send_from_directory
from flask_cors import CORS
from werkzeug.utils import secure_filename

from hello import (
    JOBS_DIR,
    create_job_workspace,
    is_supported_audio_file,
    run_audio_to_score_pipeline,
    safe_score_name,
    say_hello,
)


logging.basicConfig(
    level=logging.INFO,
    format="%(asctime)s [%(levelname)s] %(name)s: %(message)s",
)

app = Flask(__name__)
app.config["MAX_CONTENT_LENGTH"] = 200 * 1024 * 1024
CORS(app)


@app.route("/api/hello", methods=["GET"])
def healthcheck():
    return jsonify(
        {
            "code": 200,
            "result": say_hello(),
        }
    )


@app.route("/api/audio-to-score", methods=["POST"])
def audio_to_score():
    uploaded_file = request.files.get("file")
    score_title = request.form.get("score_title", "").strip()

    if uploaded_file is None or uploaded_file.filename == "":
        return jsonify({"code": 400, "message": "Missing audio file."}), 400

    if not is_supported_audio_file(uploaded_file.filename):
        return (
            jsonify({"code": 400, "message": "Unsupported audio format."}),
            400,
        )

    workspace = create_job_workspace()
    original_name = secure_filename(uploaded_file.filename)
    source_extension = Path(original_name).suffix.lower()
    source_basename = safe_score_name(Path(original_name).stem, fallback="audio")
    source_path = workspace.upload_dir / f"{source_basename}{source_extension}"
    uploaded_file.save(source_path)

    try:
        artifacts = run_audio_to_score_pipeline(
            source_path=source_path,
            score_title=score_title or source_basename,
            workspace=workspace,
        )
    except Exception as exc:  # noqa: BLE001
        app.logger.exception("Audio-to-score pipeline failed")
        return jsonify({"code": 500, "message": str(exc)}), 500

    return jsonify(
        {
            "code": 200,
            "message": "Audio converted to score successfully.",
            "data": {
                "job_id": workspace.job_id,
                "original_filename": uploaded_file.filename,
                "score_title": score_title or source_basename,
                "source_audio": build_file_payload(workspace.job_id, artifacts["source_audio"]),
                "separated_instrumental": build_optional_file_payload(
                    workspace.job_id, artifacts["separated_instrumental"]
                ),
                "separated_vocals": build_optional_file_payload(
                    workspace.job_id, artifacts["separated_vocals"]
                ),
                "midi": build_file_payload(workspace.job_id, artifacts["midi"]),
                "note_events": build_file_payload(
                    workspace.job_id, artifacts["note_events"]
                ),
                "score_pdf": build_file_payload(
                    workspace.job_id, artifacts["score_pdf"]
                ),
                "score_mscz": build_file_payload(
                    workspace.job_id, artifacts["score_mscz"]
                ),
                "score_musicxml": build_file_payload(
                    workspace.job_id, artifacts["score_musicxml"]
                ),
            },
        }
    )


@app.route("/api/jobs/<job_id>/files/<path:filename>", methods=["GET"])
def download_job_file(job_id: str, filename: str):
    job_dir = (JOBS_DIR / job_id).resolve()
    if not job_dir.exists():
        return jsonify({"code": 404, "message": "Job not found."}), 404

    target_file = (job_dir / filename).resolve()
    if job_dir not in target_file.parents:
        return jsonify({"code": 403, "message": "Invalid file path."}), 403
    if not target_file.exists():
        return jsonify({"code": 404, "message": "File not found."}), 404

    relative_dir = target_file.parent.relative_to(job_dir)
    return send_from_directory(str(job_dir / relative_dir), target_file.name)


def build_file_payload(job_id: str, absolute_path: Path) -> dict:
    job_dir = (JOBS_DIR / job_id).resolve()
    relative_path = absolute_path.resolve().relative_to(job_dir)
    url_path = str(relative_path).replace("\\", "/")
    return {
        "name": absolute_path.name,
        "url": f"http://127.0.0.1:5000/api/jobs/{job_id}/files/{url_path}",
    }


def build_optional_file_payload(job_id: str, absolute_path: Path | None) -> dict | None:
    if absolute_path is None:
        return None
    return build_file_payload(job_id, absolute_path)


if __name__ == "__main__":
    app.run(host="127.0.0.1", port=5000, debug=True)
