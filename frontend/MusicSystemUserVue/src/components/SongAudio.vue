<template>
  <div class="song-audio">
    <audio
      ref="player"
      :src="url"
      crossorigin="anonymous"
      preload="auto"
      @canplaythrough="startPlay"
      @ended="ended"
      @timeupdate="timeupdate"
    ></audio>
  </div>
</template>

<script>
import { mapGetters } from "vuex"

export default {
  name: "song-audio",
  computed: {
    ...mapGetters([
      "id",
      "url",
      "isPlay",
      "curTime",
      "changeTime",
      "autoNext",
      "volume"
    ])
  },
  watch: {
    id(newValue) {
      if (newValue) {
        this.$store.commit("setIsPlay", true)
      }
    },
    isPlay() {
      this.togglePlay()
    },
    changeTime() {
      if (this.$refs.player) {
        this.$refs.player.currentTime = this.changeTime
      }
    },
    volume(value) {
      if (this.$refs.player) {
        this.$refs.player.volume = value
      }
    }
  },
  methods: {
    startPlay() {
      const player = this.$refs.player
      if (player && player.duration) {
        this.$store.commit("setDuration", player.duration)
      }

      if (this.isPlay) {
        this.togglePlay()
      }
    },
    togglePlay() {
      const player = this.$refs.player
      if (!player) {
        return
      }

      if (this.isPlay) {
        player.play().catch(() => {})
      } else {
        player.pause()
      }
    },
    seekToTime(time) {
      const player = this.$refs.player
      if (!player) {
        return
      }

      player.currentTime = time
      this.$store.commit("setCurTime", time)
      this.$store.commit("setChangeTime", time)

      if (!this.isPlay) {
        this.$store.commit("setIsPlay", true)
      }
    },
    ended() {
      this.$store.commit("setIsPlay", false)
      this.$store.commit("setCurTime", 0)
      this.$store.commit("setChangeTime", 0)
      this.$store.commit("setAutoNext", !this.autoNext)
    },
    timeupdate() {
      if (!this.$refs.player) {
        return
      }

      this.$store.commit("setCurTime", this.$refs.player.currentTime)
    }
  },
  mounted() {
    if (!this.$root.$refs) {
      this.$root.$refs = {}
    }

    this.$root.$refs.player = this.$refs.player
    this.$root.$on("seekToTime", this.seekToTime)

    if (typeof this.volume === "number") {
      this.$refs.player.volume = this.volume
    }
  },
  beforeDestroy() {
    this.$root.$off("seekToTime", this.seekToTime)
  }
}
</script>

<style scoped>
.song-audio {
  position: relative;
}

audio {
  position: absolute;
  opacity: 0;
  pointer-events: none;
}
</style>
