<template>
  <div class="audio-to-score-page">
    <div class="audio-to-score-page__hero">
      <div class="audio-to-score-page__overlay"></div>
      <div class="content audio-to-score-page__content">
        <div class="audio-to-score-page__intro">

          <h2 class="audio-to-score-page__title">音频转谱</h2>

        </div>

        <div class="audio-to-score-card">
          <div class="audio-to-score-card__section">
            <label class="audio-to-score-card__label">谱面标题</label>
            <input
              v-model.trim="scoreTitle"
              class="audio-to-score-card__input"
              type="text"
              placeholder="例如：夜曲主旋律"
            />
          </div>

          <div class="audio-to-score-card__section">
            <label class="audio-to-score-card__label">音频文件</label>
            <div class="file-picker">
              <input
                ref="audioInput"
                class="file-picker__native"
                type="file"
                accept="audio/*,.mp3,.wav,.flac,.m4a,.ogg,.aac,.wma"
                @change="handleFileChange"
              />
              <button class="primary-btn" type="button" @click="openFilePicker">
                选择音频
              </button>
              <span class="file-picker__name">
                {{ selectedFile ? selectedFile.name : "未选择文件" }}
              </span>
            </div>
            <p class="audio-to-score-card__hint">
              建议上传单旋律或单乐器更明显的音频，Basic Pitch 的转写效果会更稳定。
            </p>
          </div>

          <div class="audio-to-score-card__section">
            <div class="actions">
              <button class="primary-btn" type="button" :disabled="processing" @click="convertAudio">
                {{ processing ? "正在转换..." : "开始生成五线谱" }}
              </button>
              <button class="ghost-btn" type="button" :disabled="processing && !resultData" @click="resetPage">
                清空结果
              </button>
            </div>
          </div>

          <div v-if="processing" class="progress-panel">
            <div class="progress-panel__item">
              <span class="progress-panel__index">01</span>
              <span>UVR5 分离音频</span>
            </div>
            <div class="progress-panel__item">
              <span class="progress-panel__index">02</span>
              <span>Basic Pitch 转 MIDI</span>
            </div>
            <div class="progress-panel__item">
              <span class="progress-panel__index">03</span>
              <span>MuseScore 导出五线谱</span>
            </div>
          </div>

          <div v-if="errorMessage" class="status-box status-box--error">
            {{ errorMessage }}
          </div>

          <div v-if="resultData" class="result-panel">
            <div class="status-box status-box--success">
              处理完成。可以直接下载分离音频、MIDI、MuseScore 工程和 PDF 五线谱。
            </div>

            <div class="result-panel__group">
              <h3>结果文件</h3>
              <div class="download-grid">
                <a
                  v-for="file in resultFiles"
                  :key="file.name"
                  class="download-card"
                  :href="file.url"
                  target="_blank"
                  rel="noopener noreferrer"
                >
                  <span class="download-card__label">{{ file.label }}</span>
                  <span class="download-card__name">{{ file.name }}</span>
                </a>
              </div>
            </div>

            <div v-if="hasSeparatedAudio" class="result-panel__group">
              <h3>分离结果试听</h3>
              <div class="audio-preview-grid">
                <div v-if="resultData.separated_vocals" class="audio-preview-card">
                  <span class="audio-preview-card__label">人声</span>
                  <span class="audio-preview-card__name">{{ resultData.separated_vocals.name }}</span>
                  <audio class="result-panel__audio" :src="resultData.separated_vocals.url" controls></audio>
                </div>
                <div v-if="resultData.separated_instrumental" class="audio-preview-card">
                  <span class="audio-preview-card__label">伴奏</span>
                  <span class="audio-preview-card__name">{{ resultData.separated_instrumental.name }}</span>
                  <audio class="result-panel__audio" :src="resultData.separated_instrumental.url" controls></audio>
                </div>
              </div>
            </div>
          </div>

          <div v-if="!processing && !resultData && !errorMessage" class="empty-state">
            选择一个音频文件后即可开始转换。
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
const audioHost = (typeof window !== "undefined" && window.location && window.location.hostname)
  ? window.location.hostname
  : "localhost";
const API_BASE_URL = process.env.VUE_APP_AUDIO_API_BASE_URL || `http://${audioHost}:5000`;

export default {
  name: "AudioToScore",
  data() {
    return {
      processing: false,
      selectedFile: null,
      scoreTitle: "",
      resultData: null,
      errorMessage: ""
    };
  },
  computed: {
    hasSeparatedAudio() {
      return Boolean(
        this.resultData &&
        (this.resultData.separated_vocals || this.resultData.separated_instrumental)
      );
    },
    resultFiles() {
      if (!this.resultData) {
        return [];
      }

      return [
        this.buildDownloadItem("原始音频", this.resultData.source_audio),
        this.buildDownloadItem("人声", this.resultData.separated_vocals),
        this.buildDownloadItem("伴奏", this.resultData.separated_instrumental),
        this.buildDownloadItem("MIDI", this.resultData.midi),
        this.buildDownloadItem("音符事件 CSV", this.resultData.note_events),
        this.buildDownloadItem("五线谱 PDF", this.resultData.score_pdf),
        this.buildDownloadItem("MuseScore 工程", this.resultData.score_mscz),
        this.buildDownloadItem("MusicXML", this.resultData.score_musicxml)
      ].filter(Boolean);
    }
  },
  methods: {
    openFilePicker() {
      this.$refs.audioInput.click();
    },

    handleFileChange(event) {
      const files = event.target.files || [];
      this.selectedFile = files.length ? files[0] : null;
      this.errorMessage = "";
    },

    buildDownloadItem(label, payload) {
      if (!payload) {
        return null;
      }
      return {
        label,
        name: payload.name,
        url: payload.url
      };
    },

    async convertAudio() {
      if (!this.selectedFile) {
        this.errorMessage = "请先选择一个音频文件。";
        return;
      }

      this.processing = true;
      this.errorMessage = "";
      this.resultData = null;

      const formData = new FormData();
      formData.append("file", this.selectedFile);
      formData.append("score_title", this.scoreTitle || this.selectedFile.name);

      try {
        const response = await fetch(`${API_BASE_URL}/api/audio-to-score`, {
          method: "POST",
          body: formData
        });
        const payload = await response.json();

        if (!response.ok || payload.code !== 200) {
          throw new Error(payload.message || "转换失败");
        }

        this.resultData = payload.data;
      } catch (error) {
        console.error(error);
        this.errorMessage = error.message || "转换失败";
      } finally {
        this.processing = false;
      }
    },

    resetPage() {
      this.processing = false;
      this.selectedFile = null;
      this.scoreTitle = "";
      this.resultData = null;
      this.errorMessage = "";
      if (this.$refs.audioInput) {
        this.$refs.audioInput.value = "";
      }
    }
  }
};
</script>

<style scoped>
.audio-to-score-page {
  position: relative;
  min-height: calc(100vh - 98px);
  padding: 110px 0 56px;
  overflow: hidden;
  background:
    radial-gradient(circle at top left, rgba(242, 193, 216, 0.14), transparent 28%),
    radial-gradient(circle at top right, rgba(211, 180, 255, 0.14), transparent 26%),
    linear-gradient(180deg, rgba(15, 15, 16, 0.98) 0%, rgba(4, 4, 5, 1) 100%);
}

.audio-to-score-page::before {
  content: "";
  position: absolute;
  inset: 0;
  background-image:
    linear-gradient(rgba(255, 255, 255, 0.03) 1px, transparent 1px),
    linear-gradient(90deg, rgba(255, 255, 255, 0.03) 1px, transparent 1px);
  background-size: 26px 26px;
  pointer-events: none;
}

.audio-to-score-page__hero {
  position: relative;
  z-index: 1;
}

.audio-to-score-page__overlay {
  position: absolute;
  inset: 0;
  pointer-events: none;
}

.audio-to-score-page__content {
  position: relative;
  z-index: 1;
  width: 1320px;
  max-width: calc(100vw - 32px);
  margin: 0 auto;
}

.audio-to-score-page__intro {
  max-width: 820px;
  margin: 0 auto 28px;
  text-align: center;
}

.eyebrow {
  margin: 0 0 12px;
  color: #f0bfd6;
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 0.2em;
  text-transform: uppercase;
}

.audio-to-score-page__title {
  margin: 0 0 12px;
  color: #ffffff;
  font-size: clamp(32px, 4vw, 48px);
  line-height: 1.12;
}

.audio-to-score-page__desc {
  margin: 0;
  color: rgba(255, 255, 255, 0.72);
  font-size: 16px;
  line-height: 1.8;
}

.audio-to-score-card {
  max-width: 920px;
  margin: 0 auto;
  padding: 32px;
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 28px;
  background: linear-gradient(180deg, rgba(255, 255, 255, 0.07), rgba(255, 255, 255, 0.035));
  box-shadow: 0 22px 56px rgba(0, 0, 0, 0.32);
  backdrop-filter: blur(16px);
}

.audio-to-score-card__section + .audio-to-score-card__section {
  margin-top: 24px;
}

.audio-to-score-card__label {
  display: block;
  margin-bottom: 10px;
  color: rgba(255, 255, 255, 0.88);
  font-size: 14px;
  font-weight: 700;
}

.audio-to-score-card__input {
  width: 100%;
  padding: 14px 16px;
  border: 1px solid rgba(255, 255, 255, 0.12);
  border-radius: 14px;
  background: rgba(255, 255, 255, 0.94);
  color: #1f2937;
  font-size: 15px;
  outline: none;
  transition: border-color 0.2s ease, box-shadow 0.2s ease;
}

.audio-to-score-card__input:focus {
  border-color: #d08ad8;
  box-shadow: 0 0 0 3px rgba(208, 138, 216, 0.16);
}

.audio-to-score-card__hint {
  margin: 10px 0 0;
  color: rgba(255, 255, 255, 0.62);
  font-size: 13px;
}

.file-picker {
  display: flex;
  align-items: center;
  gap: 14px;
  flex-wrap: wrap;
}

.file-picker__native {
  display: none;
}

.file-picker__name {
  color: rgba(255, 255, 255, 0.72);
  font-size: 14px;
}

.actions {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.primary-btn,
.ghost-btn {
  min-width: 160px;
  padding: 12px 18px;
  border-radius: 999px;
  font-size: 14px;
  font-weight: 700;
  cursor: pointer;
  transition: transform 0.2s ease, box-shadow 0.2s ease, opacity 0.2s ease;
}

.primary-btn {
  border: none;
  color: #1b1220;
  background: linear-gradient(135deg, #f2c1d8 0%, #d3b4ff 100%);
  box-shadow: 0 14px 26px rgba(211, 180, 255, 0.22);
}

.ghost-btn {
  border: 1px solid rgba(255, 255, 255, 0.14);
  color: #ffffff;
  background: rgba(255, 255, 255, 0.05);
}

.primary-btn:hover,
.ghost-btn:hover {
  transform: translateY(-1px);
}

.primary-btn:disabled,
.ghost-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
  transform: none;
  box-shadow: none;
}

.progress-panel {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 14px;
  margin-top: 24px;
}

.progress-panel__item {
  padding: 16px;
  border-radius: 16px;
  background: linear-gradient(180deg, rgba(255, 255, 255, 0.08), rgba(255, 255, 255, 0.04));
  color: rgba(255, 255, 255, 0.84);
  font-size: 14px;
  box-shadow: inset 0 0 0 1px rgba(255, 255, 255, 0.08);
}

.progress-panel__index {
  display: block;
  margin-bottom: 8px;
  color: #f0bfd6;
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 0.12em;
}

.status-box {
  margin-top: 24px;
  padding: 16px 18px;
  border-radius: 16px;
  font-size: 14px;
  line-height: 1.7;
}

.status-box--error {
  border: 1px solid rgba(239, 138, 127, 0.18);
  background: rgba(60, 22, 24, 0.72);
  color: #f7c7c2;
}

.status-box--success {
  border: 1px solid rgba(120, 214, 160, 0.18);
  background: rgba(16, 42, 29, 0.72);
  color: #c9f0d7;
}

.result-panel {
  margin-top: 24px;
}

.result-panel__group + .result-panel__group {
  margin-top: 22px;
}

.result-panel__group h3 {
  margin: 0 0 14px;
  color: #ffffff;
  font-size: 18px;
}

.download-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 14px;
}

.download-card {
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  min-height: 112px;
  padding: 18px;
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 18px;
  background: linear-gradient(180deg, rgba(255, 255, 255, 0.08), rgba(255, 255, 255, 0.04));
  color: #ffffff;
  text-decoration: none;
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}

.download-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 18px 32px rgba(0, 0, 0, 0.24);
}

.download-card__label {
  color: #f0bfd6;
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 0.08em;
  text-transform: uppercase;
}

.download-card__name {
  margin-top: 12px;
  font-size: 15px;
  line-height: 1.6;
  word-break: break-all;
  color: rgba(255, 255, 255, 0.82);
}

.result-panel__audio {
  width: 100%;
}

.audio-preview-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 14px;
}

.audio-preview-card {
  display: flex;
  flex-direction: column;
  gap: 12px;
  padding: 18px;
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 18px;
  background: linear-gradient(180deg, rgba(255, 255, 255, 0.08), rgba(255, 255, 255, 0.04));
}

.audio-preview-card__label {
  color: #f0bfd6;
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 0.08em;
  text-transform: uppercase;
}

.audio-preview-card__name {
  color: rgba(255, 255, 255, 0.82);
  font-size: 14px;
  line-height: 1.6;
  word-break: break-all;
}

.empty-state {
  margin-top: 24px;
  padding: 32px 20px;
  border: 1px dashed rgba(255, 255, 255, 0.2);
  border-radius: 18px;
  color: rgba(255, 255, 255, 0.62);
  text-align: center;
  background: rgba(255, 255, 255, 0.03);
}

@media (max-width: 768px) {
  .audio-to-score-page {
    padding: 96px 0 44px;
  }

  .audio-to-score-card {
    padding: 22px;
    border-radius: 22px;
  }

  .audio-to-score-page__title {
    font-size: 30px;
  }

  .progress-panel,
  .download-grid,
  .audio-preview-grid {
    grid-template-columns: 1fr;
  }

  .primary-btn,
  .ghost-btn {
    width: 100%;
  }
}
</style>
