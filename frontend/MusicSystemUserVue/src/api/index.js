import Axios from 'axios';
import { get, post } from './http';

export const getAllSinger = () => get('singer/allSinger');
export const getSingerOfSex = sex => get(`singer/singerOfSex?sex=${sex}`);

export const songOfSingerId = id => get(`song/singer/detail?singerId=${id}`);
export const songOfSongId = id => get(`song/detail?songId=${id}`);
export const likeSongOfName = keywords => get('song/likeSongOfName', { songName: keywords });

export const getAllSongList = () => get('songList/allSongList');
export const getSongListOfLikeTitle = keywords => get('songList/likeTitle', { title: keywords });
export const getSongListOfLikeStyle = style => get(`songList/likeStyle?style=${style}`);

export const listSongDetail = songListId => get(`listSong/detail?songListId=${songListId}`);

export const getAllConsumer = () => get('consumer/allConsumer');
export const SignUp = params => post('/consumer/add', params);
export const loginIn = params => post('/consumer/login', params);
export const getLoginStatus = () => get('/consumer/login/status');
export const logout = () => post('/consumer/logout');
export const getUserOfId = id => get(`/consumer/selectByPrimaryKey?id=${id}`);
export const updateUserMsg = params => post('/consumer/update', params);

export const download = url => Axios({
  method: 'get',
  url,
  responseType: 'blob'
});

export const setRank = params => post('/rank/add', params);
export const getRankOfSongListId = songListId => get(`/rank?songListId=${songListId}`);

export const setComment = params => post('/comment/add', params);
export const setLike = params => post('/comment/like', params);
export const getAllComment = (type, id) => {
  if (type === 0) {
    return get(`/comment/commentOfSongId?songId=${id}`);
  }
  return get(`/comment/commentOfSongListId?songListId=${id}`);
};

export const setCollect = params => post('/collect/add', params);
export const getCollectOfUserId = userId => get(`/collect/collectOfUserId?userId=${userId}`);
export const createUserSongList = params => post('/userSongList/add', params);
export const deleteUserSongList = (id, userId) => get(`/userSongList/delete?id=${id}&userId=${userId}`);
export const getUserSongListOfUserId = userId => get(`/userSongList/detail?userId=${userId}`);
export const addSongToUserSongList = params => post('/userSongListSong/add', params);
export const getUserSongListSongDetail = songListId => get(`/userSongListSong/detail?songListId=${songListId}`);

export const setConsumer = params => post('/consumer/add', params);
export const updateConsumer = params => post('/consumer/update', params);
export const delConsumer = id => get(`/consumer/delete?id=${id}`);

export const setSinger = params => post('/singer/add', params);
export const updateSinger = params => post('/singer/update', params);
export const delSinger = id => get(`/singer/delete?id=${id}`);

export const allSong = () => get('/song/allSong');
export const updateSong = params => post('/song/update', params);
export const delSong = id => get(`/song/delete?id=${id}`);
export const songOfSongName = songName => get('/song/songOfSongName', { songName });

export const setSongList = params => post('/songList/add', params);
export const updateSongList = params => post('/songList/update', params);
export const delSongList = id => get(`/songList/delete?id=${id}`);

export const listSongAdd = params => post('/listSong/add', params);
export const delListSong = (songId, songListId) => get(`/listSong/delete?songId=${songId}&songListId=${songListId}`);

export const deleteCollection = (userId, songId) => get(`/collect/delete?userId=${userId}&songId=${songId}`);

export const getCommentOfSongListId = songListId => get(`/comment/commentOfSongListId?songListId=${songListId}`);
export const deleteComment = id => get(`/comment/delete?id=${id}`);

export const getAdminDashboardDistribution = () => get('/dashboard/distribution');
export const reportSpectrumSelection = params => post('/dashboard/spectrum/select', params);
