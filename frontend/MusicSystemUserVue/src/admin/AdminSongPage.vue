<template>
  <div>
    <div class="toolbar">
      <div>
        <h2>{{ singerName }} 的歌曲</h2>
        <p>管理当前歌手名下的歌曲信息。</p>
      </div>
      <div class="toolbar-actions">
        <el-input v-model="keyword" clearable placeholder="搜索歌曲" class="search-input" />
        <el-button type="danger" plain @click="delAll">删除所选</el-button>
        <el-button type="primary" @click="openCreate">新增歌曲</el-button>
      </div>
    </div>

    <el-table border :data="filteredData" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="48" />
      <el-table-column label="封面" width="130" align="center">
        <template slot-scope="{ row }">
          <img :src="getUrl(row.pic)" class="thumb" />
          <el-upload
            :action="uploadPicUrl(row.id)"
            :before-upload="beforeImageUpload"
            :on-success="handleUploadSuccess"
            :show-file-list="false"
          >
            <el-button size="mini">上传封面</el-button>
          </el-upload>
        </template>
      </el-table-column>
      <el-table-column prop="name" label="歌曲名" min-width="180" />
      <el-table-column prop="introduction" label="专辑" min-width="160" />
      <el-table-column label="歌词" min-width="220" show-overflow-tooltip>
        <template slot-scope="{ row }">{{ lyricPreview(row.lyric) }}</template>
      </el-table-column>
      <el-table-column label="音频文件" width="120">
        <template slot-scope="{ row }">
          <el-upload
            :action="uploadSongUrl(row.id)"
            :before-upload="beforeSongUpload"
            :on-success="handleUploadSuccess"
            :show-file-list="false"
          >
            <el-button size="mini">上传歌曲</el-button>
          </el-upload>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="240" fixed="right">
        <template slot-scope="{ row }">
          <el-button size="mini" @click="togglePreview(row)">
            {{ playingId === row.id ? '暂停' : '试听' }}
          </el-button>
          <el-button size="mini" type="success" @click="openEdit(row)">编辑</el-button>
          <el-button size="mini" type="danger" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog title="新增歌曲" :visible.sync="createVisible" width="540px">
      <el-form :model="createForm" label-width="100px">
        <el-form-item label="歌曲名"><el-input v-model="createForm.name" /></el-form-item>
        <el-form-item label="专辑"><el-input v-model="createForm.introduction" /></el-form-item>
        <el-form-item label="歌词">
          <el-input v-model="createForm.lyric" type="textarea" :rows="5" />
        </el-form-item>
        <el-form-item label="MP3 文件">
          <input type="file" accept=".mp3" @change="handleSongFileChange" />
        </el-form-item>
      </el-form>
      <span slot="footer">
        <el-button @click="createVisible = false">取消</el-button>
        <el-button type="primary" @click="submitCreate">保存</el-button>
      </span>
    </el-dialog>

    <el-dialog title="编辑歌曲" :visible.sync="editVisible" width="540px">
      <el-form :model="editForm" label-width="100px">
        <el-form-item label="歌曲名"><el-input v-model="editForm.name" /></el-form-item>
        <el-form-item label="专辑"><el-input v-model="editForm.introduction" /></el-form-item>
        <el-form-item label="歌词">
          <el-input v-model="editForm.lyric" type="textarea" :rows="5" />
        </el-form-item>
      </el-form>
      <span slot="footer">
        <el-button @click="editVisible = false">取消</el-button>
        <el-button type="primary" @click="submitEdit">保存</el-button>
      </span>
    </el-dialog>

    <el-dialog title="删除歌曲" :visible.sync="delVisible" width="320px">
      <span>删除后将无法恢复。</span>
      <span slot="footer">
        <el-button @click="delVisible = false">取消</el-button>
        <el-button type="danger" @click="deleteRow">删除</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import { delSong, songOfSingerId, updateSong } from '@/api/index';
import { adminMixin } from './adminMixin';

export default {
  name: 'AdminSongPage',
  mixins: [adminMixin],
  data() {
    return {
      singerId: '',
      singerName: '',
      keyword: '',
      tableData: [],
      multipleSelection: [],
      createVisible: false,
      editVisible: false,
      delVisible: false,
      idx: null,
      createForm: {
        name: '',
        introduction: '',
        lyric: '',
        file: null
      },
      editForm: {
        id: '',
        name: '',
        introduction: '',
        lyric: ''
      },
      audio: null,
      playingId: null
    };
  },
  computed: {
    filteredData() {
      if (!this.keyword) {
        return this.tableData;
      }
      return this.tableData.filter(item => item.name && item.name.includes(this.keyword));
    }
  },
  created() {
    this.singerId = this.$route.params.id;
    this.singerName = this.$route.query.name || '歌手';
    this.getData();
  },
  mounted() {
    this.audio = new Audio();
    this.audio.addEventListener('ended', () => {
      this.playingId = null;
    });
  },
  beforeDestroy() {
    if (this.audio) {
      this.audio.pause();
      this.audio = null;
    }
  },
  methods: {
    getData() {
      songOfSingerId(this.singerId).then(res => {
        this.tableData = res;
      });
    },
    uploadPicUrl(id) {
      return `${this.host}/song/updateSongPic?id=${id}`;
    },
    uploadSongUrl(id) {
      return `${this.host}/song/updateSongUrl?id=${id}`;
    },
    beforeSongUpload(file) {
      const isMp3 = file.name.toLowerCase().endsWith('.mp3');
      if (!isMp3) {
        this.$message.error('仅支持 MP3 文件。');
        return false;
      }
      return true;
    },
    lyricPreview(value) {
      return (value || '').replace(/\[[^\]]+\]/g, '').slice(0, 80);
    },
    openCreate() {
      this.createForm = {
        name: '',
        introduction: '',
        lyric: '',
        file: null
      };
      this.createVisible = true;
    },
    openEdit(row) {
      this.editForm = {
        id: row.id,
        name: row.name,
        introduction: row.introduction,
        lyric: row.lyric
      };
      this.editVisible = true;
    },
    handleSongFileChange(event) {
      const [file] = event.target.files;
      this.createForm.file = file || null;
    },
    submitCreate() {
      if (!this.createForm.name || !this.createForm.file) {
        this.notify('歌曲名和 MP3 文件不能为空。', 'warning');
        return;
      }
      const formData = new FormData();
      formData.append('singerId', this.singerId);
      formData.append('name', `${this.singerName}-${this.createForm.name}`);
      formData.append('introduction', this.createForm.introduction || '');
      formData.append('lyric', this.createForm.lyric || '[00:00.00]暂无歌词');
      formData.append('file', this.createForm.file);

      const request = new XMLHttpRequest();
      request.onreadystatechange = () => {
        if (request.readyState !== 4) {
          return;
        }
        if (request.status === 200) {
          const res = JSON.parse(request.responseText);
          if (res.code === 1) {
            this.notify('保存成功', 'success');
            this.createVisible = false;
            this.getData();
          } else {
            this.notify(res.msg || '保存失败', 'error');
          }
        } else {
          this.notify('上传失败', 'error');
        }
      };
      request.open('POST', `${this.host}/song/add`, true);
      request.send(formData);
    },
    submitEdit() {
      const params = new URLSearchParams();
      params.append('id', this.editForm.id);
      params.append('name', this.editForm.name);
      params.append('introduction', this.editForm.introduction);
      params.append('lyric', this.editForm.lyric || '[00:00.00]暂无歌词');
      updateSong(params).then(res => {
        if (res.code === 1) {
          this.notify('保存成功', 'success');
          this.editVisible = false;
          this.getData();
        } else {
          this.notify(res.msg || '保存失败', 'error');
        }
      });
    },
    deleteRow() {
      const target = this.idx;
      if (!target) {
        return;
      }
      delSong(typeof target === 'object' ? target.id : target).then(res => {
        if (res) {
          this.notify('删除成功', 'success');
          this.getData();
        } else {
          this.notify('删除失败', 'error');
        }
      });
      this.delVisible = false;
    },
    togglePreview(row) {
      if (!row.url) {
        this.notify('该歌曲暂未上传可播放文件。', 'warning');
        return;
      }
      if (this.playingId === row.id && this.audio && !this.audio.paused) {
        this.audio.pause();
        this.playingId = null;
        return;
      }
      this.audio.pause();
      this.audio.src = `${this.host}${row.url}`;
      this.audio.play();
      this.playingId = row.id;
    }
  }
};
</script>

<style scoped>
.toolbar {
  display: flex;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 16px;
}

.toolbar p {
  margin: 8px 0 0;
  color: #6b7280;
}

.toolbar-actions {
  display: flex;
  gap: 12px;
  align-items: center;
}

.search-input {
  width: 240px;
}

.thumb {
  width: 72px;
  height: 72px;
  object-fit: cover;
  border-radius: 8px;
  display: block;
  margin: 0 auto 8px;
}
</style>
