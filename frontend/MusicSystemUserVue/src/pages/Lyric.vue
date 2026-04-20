<template>
  <div class="lyric-page">
    <canvas ref="spectrum" class="spectrum-bg"></canvas>

    <div class="lyric-container">
      <h2 class="song-title">{{ title }}</h2>
      <p class="singer">{{ artist }}</p>

      <div class="switch-wrapper">
        <div class="switch-btn" @click="showList = !showList">
          切换频谱 ({{ spectrumType + 1 }}/8)
        </div>
        <div class="spectrum-popup" v-if="showList">
          <div
            v-for="item in spectrumList"
            :key="item.type"
            class="spectrum-option"
            :class="{ active: spectrumType === item.type }"
            @click="selectSpectrum(item.type)"
          >
            {{ item.name }}
          </div>
        </div>
      </div>

      <!-- 歌词区域：可滚动查看全部 -->
      <div class="lyric-stage" ref="lyricStage">
        <div
          class="lyric-track"
          :style="trackStyle"
        >
          <div
            v-for="(item, index) in lyr"
            :key="index"
            class="lyric-line"
            :class="{
              active: currentLyricIndex === index,
              passed: currentLyricIndex > index,
              upcoming: currentLyricIndex < index
            }"
            @click="seekToLine(index)"
          >
            <span class="lyric-text">{{ item[1] }}</span>
          </div>
        </div>
      </div>

      <div class="no-lyric" v-if="!lyr.length">暂无歌词</div>
    </div>
  </div>
</template>

<script>
import { mixin } from "../mixins";
import { mapGetters } from "vuex";
import { reportSpectrumSelection } from "../api";

const SPECTRUM_STORAGE_KEY = "lyricSpectrumType";

function getSavedSpectrumType() {
  if (typeof window === "undefined" || !window.sessionStorage) {
    return 0;
  }

  try {
    const rawValue = window.sessionStorage.getItem(SPECTRUM_STORAGE_KEY);
    const parsedValue = Number(JSON.parse(rawValue));

    if (Number.isInteger(parsedValue) && parsedValue >= 0 && parsedValue <= 7) {
      return parsedValue;
    }
  } catch (e) {
    return 0;
  }

  return 0;
}

export default {
  name: "Lyric",
  mixins: [mixin],
  data() {
    return {
      lyr: [],
      currentLyricIndex: -1,
      audioContext: null,
      analyser: null,
      animationFrameId: null,
      spectrumType: getSavedSpectrumType(),
      particles: [],
      historyData: [],
      historyIndex: 0,
      spectrumInitTimer: null,
      showList: false,
      spectrumList: [
        { type: 0, name: "无频谱" },
        { type: 1, name: "霓虹竖条" },
        { type: 2, name: "圆形辐射" },
        { type: 3, name: "粒子音场" },
        { type: 4, name: "频谱隧道" },
        { type: 5, name: "频谱瀑布" },
        { type: 6, name: "心跳波形" },
        { type: 7, name: "螺旋星系" },
      ],
      // 滚动相关
      scrollY: 0,
      targetScrollY: 0,
      lineHeight: 56,
      stageHeight: 0,
      isDragging: false,
      dragStartY: 0,
      scrollStartY: 0,
      paddingVertical: 120,
    };
  },
  computed: {
    ...mapGetters([
      "curTime",
      "id",
      "lyric",
      "isPlay",
      "title",
      "artist",
    ]),
    trackStyle() {
      return {
        transform: `translateY(${-this.scrollY}px)`,
        transition: 'transform 0.6s cubic-bezier(0.25, 0.46, 0.45, 0.94)'
      };
    },
  },
  watch: {
    id() {
      this.applyCurrentLyric();
    },
    lyric: {
      deep: true,
      handler() {
        this.applyCurrentLyric();
      }
    },
    curTime(val) {
      this.syncLyric(val);
    },
    isPlay(val) {
      if (val && this.audioContext) {
        this.audioContext.resume();
      }
    },
    currentLyricIndex(newIndex) {
      if (newIndex >= 0 && !this.isDragging) {
        this.calculateTargetScroll(newIndex);
      }
    },
  },
  methods: {
    persistSpectrumType(type) {
      if (this.$root) {
        this.$root.__lyricSpectrumType = type;
      }

      if (typeof window === "undefined" || !window.sessionStorage) {
        return;
      }

      window.sessionStorage.setItem(SPECTRUM_STORAGE_KEY, JSON.stringify(type));
    },

    restoreSpectrumType() {
      const savedType = this.$root && Number.isInteger(this.$root.__lyricSpectrumType)
        ? this.$root.__lyricSpectrumType
        : getSavedSpectrumType();

      this.spectrumType = savedType;
      this.persistSpectrumType(savedType);
    },

    applyCurrentLyric() {
      this.lyr = Array.isArray(this.lyric) ? this.lyric : [];
      this.currentLyricIndex = -1;
      this.scrollY = 0;
      this.targetScrollY = 0;
      this.$nextTick(() => {
        this.updateStageHeight();
      });
    },
    selectSpectrum(type) {
      if (type === this.spectrumType) {
        this.showList = false;
        return;
      }
      this.spectrumType = type;
      this.persistSpectrumType(type);
      this.showList = false;
      this.reportSpectrumSelection(type);
    },

    reportSpectrumSelection(type) {
      const params = new URLSearchParams();
      params.append("spectrumType", type);
      params.append("spectrumName", this.getSpectrumName(type));
      if (this.id) {
        params.append("songId", this.id);
      }
      reportSpectrumSelection(params).catch(() => {});
    },

    getSpectrumName(type) {
      const target = this.spectrumList.find((item) => item.type === type);
      return target ? target.name : "未知频谱";
    },

    parseLyric(text) {
      let lines = text.split("\n");
      let pattern = /\[\d{2}:\d{2}.(\d{3}|\d{2})\]/g;
      let result = [];
      if (!/\[.+\]/.test(text)) return [[0, text]];
      while (!pattern.test(lines[0])) lines = lines.slice(1);
      for (let item of lines) {
        let time = item.match(pattern);
        let value = item.replace(pattern, "");
        if (time) {
          for (let tItem of time) {
            let t = tItem.slice(1, -1).split(":");
            let sec = parseInt(t[0], 10) * 60 + parseFloat(t[1]);
            if (value) result.push([sec, value]);
          }
        }
      }
      result.sort((a, b) => a[0] - b[0]);
      return result;
    },

    syncLyric(curTime) {
      let index = -1;
      for (let i = 0; i < this.lyr.length; i++) {
        if (curTime >= this.lyr[i][0]) index = i;
      }
      this.currentLyricIndex = index;
    },

    updateStageHeight() {
      const stage = this.$refs.lyricStage;
      if (stage) {
        this.stageHeight = stage.clientHeight;
      }
    },

    calculateTargetScroll(index) {
      const containerCenter = this.stageHeight / 2;
      const lineCenter = (index + 0.5) * this.lineHeight;
      this.targetScrollY = lineCenter - containerCenter;

      const totalTrackHeight = this.lyr.length * this.lineHeight + this.paddingVertical * 2;
      const maxScroll = Math.max(0, totalTrackHeight - this.stageHeight);

      this.targetScrollY = Math.max(0, Math.min(this.targetScrollY, maxScroll));
      this.scrollY = this.targetScrollY;
    },

    seekToLine(index) {
      if (this.lyr[index]) {
        const time = this.lyr[index][0];
        this.$root.$emit('seekToTime', time);
      }
    },

    handleWheel(e) {
      e.preventDefault();
      const delta = e.deltaY > 0 ? 60 : -60;
      const totalTrackHeight = this.lyr.length * this.lineHeight + this.paddingVertical * 2;
      const maxScroll = Math.max(0, totalTrackHeight - this.stageHeight);

      this.targetScrollY = Math.max(0, Math.min(maxScroll, this.targetScrollY + delta));
      this.scrollY = this.targetScrollY;
    },

    handleTouchStart(e) {
      this.isDragging = true;
      this.dragStartY = e.touches[0].clientY;
      this.scrollStartY = this.scrollY;
    },
    handleTouchMove(e) {
      if (!this.isDragging) return;
      e.preventDefault();
      const delta = this.dragStartY - e.touches[0].clientY;
      const totalTrackHeight = this.lyr.length * this.lineHeight + this.paddingVertical * 2;
      const maxScroll = Math.max(0, totalTrackHeight - this.stageHeight);

      this.scrollY = Math.max(0, Math.min(maxScroll, this.scrollStartY + delta));
    },
    handleTouchEnd() {
      this.isDragging = false;
      if (this.isPlay && this.currentLyricIndex >= 0) {
        setTimeout(() => {
          this.calculateTargetScroll(this.currentLyricIndex);
        }, 800);
      }
    },

    initParticles(w, h) {
      this.particles = [];
      for (let i = 0; i < 100; i++) {
        this.particles.push({
          x: Math.random() * w,
          y: Math.random() * h,
          vx: (Math.random() - 0.5) * 2,
          vy: (Math.random() - 0.5) * 2,
          radius: Math.random() * 3 + 1,
          alpha: Math.random(),
        });
      }
    },

    resizeSpectrumCanvas() {
      const canvas = this.$refs.spectrum;
      if (!canvas) {
        return;
      }

      canvas.width = window.innerWidth;
      canvas.height = window.innerHeight;
      this.initParticles(canvas.width, canvas.height);
    },

    getOrCreateVisualizer(audio) {
      if (!this.$root.__lyricVisualizer || this.$root.__lyricVisualizer.audio !== audio) {
        const audioContext = new (window.AudioContext || window.webkitAudioContext)();
        const analyser = audioContext.createAnalyser();
        const source = audioContext.createMediaElementSource(audio);

        analyser.fftSize = 256;
        source.connect(analyser);
        analyser.connect(audioContext.destination);

        this.$root.__lyricVisualizer = {
          audio,
          audioContext,
          analyser,
          source,
        };
      }

      return this.$root.__lyricVisualizer;
    },

    clearSpectrumInitTimer() {
      if (this.spectrumInitTimer) {
        clearTimeout(this.spectrumInitTimer);
        this.spectrumInitTimer = null;
      }
    },

    initSpectrum() {
      if (!this.$root.$refs || !this.$root.$refs.player) {
        this.clearSpectrumInitTimer();
        this.spectrumInitTimer = setTimeout(() => this.initSpectrum(), 300);
        return;
      }

      this.clearSpectrumInitTimer();
      const audio = this.$root.$refs.player;
      this.resizeSpectrumCanvas();
      this.historyData = new Array(20).fill(new Uint8Array(128));
      this.historyIndex = 0;
      this.waterfallData = [];

      try {
        const visualizer = this.getOrCreateVisualizer(audio);
        this.audioContext = visualizer.audioContext;
        this.analyser = visualizer.analyser;

        if (this.isPlay && this.audioContext.state === "suspended") {
          this.audioContext.resume().catch(() => {});
        }

        this.draw();
      } catch (e) {
        console.error("Lyric spectrum init failed:", e);
      }
    },

    handleResize() {
      this.updateStageHeight();
      this.resizeSpectrumCanvas();
    },

    getSmoothData(dataArray) {
      this.historyData[this.historyIndex] = new Uint8Array(dataArray);
      this.historyIndex = (this.historyIndex + 1) % 20;
      let smoothed = new Uint8Array(dataArray.length);
      for (let i = 0; i < dataArray.length; i++) {
        let sum = 0;
        for (let j = 0; j < 20; j++) {
          sum += this.historyData[j][i] || 0;
        }
        smoothed[i] = sum / 20;
      }
      return smoothed;
    },

    draw() {
      if (!this.analyser) return;
      const canvas = this.$refs.spectrum;
      const ctx = canvas.getContext("2d");
      const w = canvas.width;
      const h = canvas.height;
      const dataArray = new Uint8Array(this.analyser.frequencyBinCount);

      const loop = () => {
        this.animationFrameId = requestAnimationFrame(loop);
        if (this.spectrumType === 0) {
          ctx.clearRect(0, 0, w, h);
          ctx.fillStyle = "rgba(10,12,22,0.94)";
          ctx.fillRect(0, 0, w, h);
          return;
        }
        this.analyser.getByteFrequencyData(dataArray);
        const smoothData = this.getSmoothData(dataArray);
        ctx.clearRect(0, 0, w, h);
        ctx.fillStyle = "rgba(10,12,22,0.94)";
        ctx.fillRect(0, 0, w, h);
        const avgFreq = smoothData.reduce((a, b) => a + b, 0) / smoothData.length;

        switch (this.spectrumType) {
          case 1: this.drawNeonBars(ctx, w, h, smoothData); break;
          case 2: this.drawCircularRays(ctx, w, h, smoothData); break;
          case 3: this.drawParticleField(ctx, w, h, smoothData, avgFreq); break;
          case 4: this.drawFrequencyTunnel(ctx, w, h, smoothData); break;
          case 5: this.drawWaterfall(ctx, w, h, smoothData); break;
          case 6: this.drawHeartBeat(ctx, w, h, smoothData, avgFreq); break;
          case 7: this.drawSpiralGalaxy(ctx, w, h, smoothData); break;
        }
      };
      loop();
    },

    drawNeonBars(ctx, w, h, data) {
      const barCount = 64;
      const barWidth = w / barCount;
      for (let i = 0; i < barCount; i++) {
        const value = data[i] / 255;
        const height = value * h * 0.6;
        const x = i * barWidth;
        const hue = (i / barCount) * 360 + (Date.now() / 20);
        const gradient = ctx.createLinearGradient(0, h, 0, h - height);
        gradient.addColorStop(0, `hsla(${hue}, 80%, 50%, 0.4)`);
        gradient.addColorStop(0.5, `hsla(${hue}, 80%, 60%, 0.8)`);
        gradient.addColorStop(1, `hsla(${hue}, 90%, 70%, 1)`);
        ctx.fillStyle = gradient;
        ctx.shadowBlur = 20;
        ctx.shadowColor = `hsla(${hue}, 80%, 50%, 0.8)`;
        ctx.fillRect(x + 2, h - height, barWidth - 4, height);
      }
      ctx.shadowBlur = 0;
    },

    drawCircularRays(ctx, w, h, data) {
      const cx = w / 2, cy = h / 2;
      ctx.save();
      ctx.translate(cx, cy);
      ctx.rotate(Date.now() / 5000);
      const count = 180;
      for (let i = 0; i < count; i++) {
        const angle = (Math.PI * 2 / count) * i;
        const value = data[i % data.length] / 255;
        const length = value * Math.min(w, h) * 0.4;
        const hue = (i / count) * 360;
        ctx.beginPath();
        ctx.moveTo(Math.cos(angle) * 80, Math.sin(angle) * 80);
        ctx.lineTo(Math.cos(angle) * (80 + length), Math.sin(angle) * (80 + length));
        ctx.lineWidth = 4;
        ctx.strokeStyle = `hsla(${hue}, 80%, 60%, ${0.3 + value * 0.7})`;
        ctx.lineCap = "round";
        ctx.stroke();
        if (value > 0.7) {
          ctx.beginPath();
          ctx.arc(Math.cos(angle) * (80 + length), Math.sin(angle) * (80 + length), 6, 0, Math.PI * 2);
          ctx.fillStyle = `hsla(${hue}, 100%, 70%, ${value})`;
          ctx.fill();
        }
      }
      ctx.restore();
    },

    drawParticleField(ctx, w, h, data, avgFreq) {
      const intensity = avgFreq / 255;
      this.particles.forEach((p, i) => {
        const dataIndex = Math.floor((i / this.particles.length) * data.length);
        const value = data[dataIndex] / 255;
        p.x += p.vx * (1 + value * 3);
        p.y += p.vy * (1 + value * 3);
        p.alpha = 0.3 + value * 0.7;
        p.radius = 1 + value * 5;
        if (p.x < 0 || p.x > w) p.vx *= -1;
        if (p.y < 0 || p.y > h) p.vy *= -1;
        ctx.beginPath();
        ctx.arc(p.x, p.y, p.radius, 0, Math.PI * 2);
        const hue = (i / this.particles.length) * 360 + (Date.now() / 10);
        ctx.fillStyle = `hsla(${hue}, 80%, 60%, ${p.alpha})`;
        ctx.shadowBlur = 10;
        ctx.shadowColor = `hsla(${hue}, 80%, 60%, 0.8)`;
        ctx.fill();
        this.particles.forEach((p2, j) => {
          if (i >= j) return;
          const dx = p.x - p2.x;
          const dy = p.y - p2.y;
          const dist = Math.sqrt(dx * dx + dy * dy);
          if (dist < 100 * intensity + 50) {
            ctx.beginPath();
            ctx.moveTo(p.x, p.y);
            ctx.lineTo(p2.x, p2.y);
            ctx.strokeStyle = `hsla(${(hue + j * 10) % 360}, 60%, 50%, ${0.2 * (1 - dist / 150)})`;
            ctx.lineWidth = 0.5;
            ctx.stroke();
          }
        });
      });
      ctx.shadowBlur = 0;
    },

    drawFrequencyTunnel(ctx, w, h, data) {
      const cx = w / 2, cy = h / 2;
      const rings = 8;
      for (let r = rings; r > 0; r--) {
        const radius = r * 60;
        const scale = 1 + (data[r * 10] / 255) * 0.5;
        ctx.save();
        ctx.translate(cx, cy);
        ctx.scale(scale, scale);
        ctx.rotate(Date.now() / (2000 + r * 500));
        ctx.beginPath();
        const sides = 6;
        for (let i = 0; i <= sides; i++) {
          const angle = (Math.PI * 2 / sides) * i;
          const x = Math.cos(angle) * radius;
          const y = Math.sin(angle) * radius;
          if (i === 0) ctx.moveTo(x, y);
          else ctx.lineTo(x, y);
        }
        const hue = (r / rings) * 120 + 200;
        ctx.strokeStyle = `hsla(${hue}, 80%, 60%, ${0.3 + (data[r * 10] / 255) * 0.7})`;
        ctx.lineWidth = 3;
        ctx.stroke();
        ctx.fillStyle = `hsla(${hue}, 60%, 30%, 0.1)`;
        ctx.fill();
        ctx.restore();
      }
    },

    drawWaterfall(ctx, w, h, data) {
      if (!this.waterfallData) this.waterfallData = [];
      this.waterfallData.unshift(new Uint8Array(data.slice(0, 64)));
      if (this.waterfallData.length > 40) this.waterfallData.pop();
      const barWidth = w / 64;
      this.waterfallData.forEach((row, yIndex) => {
        const y = yIndex * (h / 40);
        const alpha = 1 - (yIndex / 40);
        for (let i = 0; i < 64; i++) {
          const value = row[i] / 255;
          const hue = value * 120 + 200;
          ctx.fillStyle = `hsla(${hue}, 90%, ${value * 60 + 20}%, ${alpha * 0.8})`;
          ctx.fillRect(i * barWidth, y, barWidth - 1, h / 40 - 1);
        }
      });
    },

    drawHeartBeat(ctx, w, h, data, avgFreq) {
      const centerY = h / 2;
      ctx.beginPath();
      ctx.moveTo(0, centerY);
      let x = 0;
      const step = 2;
      while (x < w) {
        const dataIndex = Math.floor((x / w) * data.length);
        const value = data[dataIndex] / 255;
        const t = x * 0.06;
        const wave = Math.sin(t) * 60;
        const freqPunch = value * 220;
        const y = centerY + wave + freqPunch;
        ctx.lineTo(x, y);
        x += step;
      }
      ctx.strokeStyle = "#ff3366";
      ctx.lineWidth = 3;
      ctx.shadowBlur = 20;
      ctx.shadowColor = "#ff3366";
      ctx.stroke();
      ctx.shadowBlur = 0;
      ctx.strokeStyle = "rgba(255, 51, 102, 0.1)";
      ctx.lineWidth = 1;
      for (let i = 0; i < w; i += 50) {
        ctx.beginPath();
        ctx.moveTo(i, 0);
        ctx.lineTo(i, h);
        ctx.stroke();
      }
    },

    drawSpiralGalaxy(ctx, w, h, data) {
      const cx = w / 2, cy = h / 2;
      ctx.save();
      ctx.translate(cx, cy);
      const arms = 3;
      for (let arm = 0; arm < arms; arm++) {
        const armOffset = (Math.PI * 2 / arms) * arm;
        for (let i = 0; i < 200; i++) {
          const angle = armOffset + i * 0.1 + Date.now() / 5000;
          const dataIndex = i % data.length;
          const value = data[dataIndex] / 255;
          const radius = i * 3 + value * 50;
          const x = Math.cos(angle) * radius;
          const y = Math.sin(angle) * radius;
          const size = 2 + value * 6;
          ctx.fillStyle = `hsla(${arm * 120 + i}, 80%, 60%, ${0.3 + value * 0.7})`;
          ctx.beginPath();
          ctx.arc(x, y, size, 0, Math.PI * 2);
          ctx.fill();
        }
      }
      const centerValue = data[0] / 255;
      const gradient = ctx.createRadialGradient(0, 0, 0, 0, 0, 100 + centerValue * 100);
      gradient.addColorStop(0, "rgba(0, 0, 0, 1)");
      gradient.addColorStop(0.5, `rgba(100, 0, 200, ${centerValue})`);
      gradient.addColorStop(1, "transparent");
      ctx.fillStyle = gradient;
      ctx.beginPath();
      ctx.arc(0, 0, 200, 0, Math.PI * 2);
      ctx.fill();
      ctx.restore();
    },
  },
  mounted() {
    this.restoreSpectrumType();
    this.applyCurrentLyric();
    this.$nextTick(() => {
      this.updateStageHeight();
      this.initSpectrum();
    });

    const stage = this.$refs.lyricStage;
    if (stage) {
      stage.addEventListener('wheel', this.handleWheel, { passive: false });
      stage.addEventListener('touchstart', this.handleTouchStart, { passive: true });
      stage.addEventListener('touchmove', this.handleTouchMove, { passive: false });
      stage.addEventListener('touchend', this.handleTouchEnd);
    }

    window.addEventListener('resize', this.handleResize);
  },
  beforeDestroy() {
    cancelAnimationFrame(this.animationFrameId);
    this.clearSpectrumInitTimer();
    const stage = this.$refs.lyricStage;
    if (stage) {
      stage.removeEventListener('wheel', this.handleWheel);
      stage.removeEventListener('touchstart', this.handleTouchStart);
      stage.removeEventListener('touchmove', this.handleTouchMove);
      stage.removeEventListener('touchend', this.handleTouchEnd);
    }
    window.removeEventListener('resize', this.handleResize);
  },
};
</script>

<style scoped>
.lyric-page {
  position: relative;
  width: 100vw;
  min-height: 100vh;
  overflow: hidden;
  pointer-events: none;
}

.spectrum-bg {
  position: fixed;
  left: 0;
  top: 0;
  width: 100vw;
  height: 100vh;
  z-index: 0;
  pointer-events: none;
}

.lyric-container {
  position: relative;
  z-index: 1;
  max-width: 700px;
  margin: 0 auto;
  padding: 120px 20px 80px;
  text-align: center;
  pointer-events: auto;
  display: flex;
  flex-direction: column;
  align-items: center;
  min-height: 100vh;
  box-sizing: border-box;
}

.song-title {
  font-size: 22px;
  color: #fff;
  font-weight: 700;
  margin-bottom: 4px;
  opacity: 0.95;
  text-shadow: 0 0 10px rgba(255,255,255,0.3);
}

.singer {
  font-size: 13px;
  color: #aaa;
  margin-bottom: 12px;
}

.switch-wrapper {
  position: relative;
  display: inline-block;
  margin-bottom: 20px;
  z-index: 10;
}

.switch-btn {
  padding: 6px 16px;
  background: linear-gradient(135deg, rgba(26, 115, 232, 0.3), rgba(138, 43, 226, 0.3));
  color: #fff;
  border-radius: 999px;
  cursor: pointer;
  font-size: 12px;
  font-weight: 500;
  transition: all 0.3s;
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.1);
}

.switch-btn:hover {
  background: linear-gradient(135deg, rgba(26, 115, 232, 0.5), rgba(138, 43, 226, 0.5));
  transform: scale(1.05);
}

.spectrum-popup {
  position: absolute;
  top: calc(100% + 8px);
  left: 50%;
  transform: translateX(-50%);
  width: 150px;
  background: rgba(18, 20, 32, 0.98);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 12px;
  padding: 6px;
  backdrop-filter: blur(10px);
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.3);
  z-index: 999;
}

.spectrum-option {
  padding: 8px 12px;
  color: #eee;
  font-size: 13px;
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.2s;
  text-align: left;
}

.spectrum-option:hover {
  background: rgba(26, 115, 232, 0.3);
}

.spectrum-option.active {
  background: linear-gradient(135deg, #1a73e8, #8a2be2);
  color: #fff;
  font-weight: 500;
}

.lyric-stage {
  position: relative;
  width: 100%;
  flex: 1;
  min-height: 300px;
  max-height: calc(100vh - 220px);
  overflow: hidden;
  cursor: grab;
  user-select: none;
  -webkit-user-select: none;
}

.lyric-stage:active {
  cursor: grabbing;
}

.lyric-track {
  position: absolute;
  left: 0;
  right: 0;
  top: 0;
  padding: 20px 0 120px;
  will-change: transform;
}

.lyric-line {
  height: 56px;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.5s cubic-bezier(0.4, 0, 0.2, 1);
  cursor: pointer;
  position: relative;
}

.lyric-line:hover {
  background: rgba(255,255,255,0.03);
}

.lyric-text {
  font-size: 16px;
  color: #666;
  transition: all 0.5s cubic-bezier(0.4, 0, 0.2, 1);
  max-width: 90%;
  line-height: 1.4;
  font-weight: 400;
}

.lyric-line.passed .lyric-text {
  font-size: 15px;
  color: #444;
  opacity: 0.5;
  transform: scale(0.95);
}

.lyric-line.active {
  z-index: 10;
}

.lyric-line.active .lyric-text {
  font-size: 22px;
  color: #ffcc66 !important;
  font-weight: 700;
  transform: scale(1.05);
  text-shadow:
    0 0 8px rgba(255,255,255,0.4),
    0 0 16px rgba(26, 115, 232, 0.3);
  letter-spacing: 0.5px;
  opacity: 1 !important;
}

.lyric-line.upcoming .lyric-text {
  color: #777;
  opacity: 0.8;
}

.lyric-line.active + .lyric-line .lyric-text,
.lyric-line:has(+ .active) .lyric-text {
  font-size: 17px;
  color: #ccc;
  opacity: 0.9;
}

.no-lyric {
  color: #666;
  font-size: 16px;
  margin-top: 100px;
  opacity: 0.6;
}

@media (max-height: 700px) {
  .lyric-container {
    padding: 80px 16px 60px;
  }
  .lyric-line {
    height: 48px;
  }
  .lyric-line.active .lyric-text {
    font-size: 20px;
  }
  .lyric-text {
    font-size: 15px;
  }
}

@media (max-height: 600px) {
  .lyric-stage {
    min-height: 200px;
  }
  .lyric-line {
    height: 44px;
  }
}
</style>
