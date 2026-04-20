const readSessionValue = (key, fallback) => {
  const rawValue = window.sessionStorage.getItem(key)
  if (rawValue === null) {
    return fallback
  }
  return JSON.parse(rawValue)
}

const song = {
  state: {
    listOfSongs: [],
    playList: [],
    isPlay: false,
    url: '',
    id: '',
    playButtonUrl: '#icon-bofang',
    duration: 0,
    curTime: 0,
    changeTime: 0,
    title: '',
    artist: '',
    picUrl: '',
    autoNext: true,
    lyric: [],
    tempList: {},
    listIndex: null,
    volume: 0.5,
    playMode: 'sequence'
  },
  getters: {
    playList: state => {
      return state.playList.length ? state.playList : readSessionValue('playList', [])
    },
    listOfSongs: state => {
      return state.listOfSongs.length ? state.listOfSongs : readSessionValue('listOfSongs', [])
    },
    isPlay: state => {
      return state.isPlay || readSessionValue('isPlay', false)
    },
    url: state => {
      return state.url || readSessionValue('url', '')
    },
    id: state => {
      return state.id || readSessionValue('id', '')
    },
    playButtonUrl: state => {
      return state.playButtonUrl || readSessionValue('playButtonUrl', '#icon-bofang')
    },
    duration: state => {
      return state.duration || readSessionValue('duration', 0)
    },
    curTime: state => {
      return state.curTime || readSessionValue('curTime', 0)
    },
    changeTime: state => {
      return state.changeTime || readSessionValue('changeTime', 0)
    },
    title: state => {
      return state.title || readSessionValue('title', '')
    },
    artist: state => {
      return state.artist || readSessionValue('artist', '')
    },
    picUrl: state => {
      return state.picUrl || readSessionValue('picUrl', '')
    },
    autoNext: state => {
      return state.autoNext === true ? true : readSessionValue('autoNext', true)
    },
    lyric: state => {
      return state.lyric.length ? state.lyric : readSessionValue('lyric', [])
    },
    tempList: state => {
      return Object.keys(state.tempList).length ? state.tempList : readSessionValue('tempList', {})
    },
    listIndex: state => {
      return state.listIndex !== null ? state.listIndex : readSessionValue('listIndex', null)
    },
    volume: state => {
      return typeof state.volume === 'number' ? state.volume : readSessionValue('volume', 0.5)
    },
    playMode: state => {
      return state.playMode || readSessionValue('playMode', 'sequence')
    }
  },
  mutations: {
    setPlayList: (state, playList) => {
      state.playList = playList
      window.sessionStorage.setItem('playList', JSON.stringify(playList))
    },
    addToPlayList: (state, currentSong) => {
      const exists = state.playList.findIndex(item => item.id === currentSong.id)
      if (exists === -1) {
        state.playList.push(currentSong)
        window.sessionStorage.setItem('playList', JSON.stringify(state.playList))
      }
    },
    removeFromPlayList: (state, index) => {
      state.playList.splice(index, 1)
      window.sessionStorage.setItem('playList', JSON.stringify(state.playList))
    },
    clearPlayList: state => {
      state.playList = []
      window.sessionStorage.setItem('playList', JSON.stringify([]))
    },
    setListOfSongs: (state, listOfSongs) => {
      state.listOfSongs = listOfSongs
      window.sessionStorage.setItem('listOfSongs', JSON.stringify(listOfSongs))
    },
    setIsPlay: (state, isPlay) => {
      state.isPlay = isPlay
      window.sessionStorage.setItem('isPlay', JSON.stringify(isPlay))
    },
    setUrl: (state, url) => {
      state.url = url
      window.sessionStorage.setItem('url', JSON.stringify(url))
    },
    setId: (state, id) => {
      state.id = id
      window.sessionStorage.setItem('id', JSON.stringify(id))
    },
    setPlayButtonUrl: (state, playButtonUrl) => {
      state.playButtonUrl = playButtonUrl
      window.sessionStorage.setItem('playButtonUrl', JSON.stringify(playButtonUrl))
    },
    setDuration: (state, duration) => {
      state.duration = duration
      window.sessionStorage.setItem('duration', JSON.stringify(duration))
    },
    setCurTime: (state, curTime) => {
      state.curTime = curTime
      window.sessionStorage.setItem('curTime', JSON.stringify(curTime))
    },
    setChangeTime: (state, changeTime) => {
      state.changeTime = changeTime
      window.sessionStorage.setItem('changeTime', JSON.stringify(changeTime))
    },
    setTitle: (state, title) => {
      state.title = title
      window.sessionStorage.setItem('title', JSON.stringify(title))
    },
    setArtist: (state, artist) => {
      state.artist = artist
      window.sessionStorage.setItem('artist', JSON.stringify(artist))
    },
    setPicUrl: (state, picUrl) => {
      state.picUrl = picUrl
      window.sessionStorage.setItem('picUrl', JSON.stringify(picUrl))
    },
    setAutoNext: (state, autoNext) => {
      state.autoNext = autoNext
      window.sessionStorage.setItem('autoNext', JSON.stringify(autoNext))
    },
    setLyric: (state, lyric) => {
      state.lyric = lyric
      window.sessionStorage.setItem('lyric', JSON.stringify(lyric))
    },
    setTempList: (state, tempList) => {
      state.tempList = tempList
      window.sessionStorage.setItem('tempList', JSON.stringify(tempList))
    },
    setListIndex: (state, listIndex) => {
      state.listIndex = listIndex
      window.sessionStorage.setItem('listIndex', JSON.stringify(listIndex))
    },
    setVolume: (state, volume) => {
      state.volume = volume
      window.sessionStorage.setItem('volume', JSON.stringify(volume))
    },
    setPlayMode: (state, playMode) => {
      state.playMode = playMode
      window.sessionStorage.setItem('playMode', JSON.stringify(playMode))
    }
  }
}

export default song
