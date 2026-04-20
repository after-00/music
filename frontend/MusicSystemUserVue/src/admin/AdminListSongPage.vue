<template>
  <div>
    <div class="toolbar">
      <div>
        <h2>歌单歌曲管理</h2>
        <p>管理当前歌单中包含的歌曲。</p>
      </div>
      <div class="toolbar-actions">
        <el-input v-model="keyword" clearable placeholder="搜索歌曲" class="search-input" />
        <el-button type="danger" plain @click="delAll">批量删除</el-button>
        <el-button type="primary" @click="dialogVisible = true">添加歌曲</el-button>
      </div>
    </div>

    <el-table border :data="filteredData" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="48" />
      <el-table-column prop="name" label="歌曲名" min-width="220" />
      <el-table-column label="操作" width="120">
        <template slot-scope="{ row }">
          <el-button size="mini" type="danger" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog title="向歌单添加歌曲" :visible.sync="dialogVisible" width="440px">
      <el-form :model="form" label-width="120px">
        <el-form-item label="歌手名"><el-input v-model="form.singerName" /></el-form-item>
        <el-form-item label="歌曲名"><el-input v-model="form.songName" /></el-form-item>
      </el-form>
      <span slot="footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitAdd">保存</el-button>
      </span>
    </el-dialog>

    <el-dialog title="删除歌曲" :visible.sync="delVisible" width="320px">
      <span>删除后无法恢复，确认删除吗？</span>
      <span slot="footer">
        <el-button @click="delVisible = false">取消</el-button>
        <el-button type="danger" @click="deleteRow">删除</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import { delListSong, listSongAdd, listSongDetail, songOfSongId, songOfSongName } from '@/api/index';
import { adminMixin } from './adminMixin';

export default {
  name: 'AdminListSongPage',
  mixins: [adminMixin],
  data() {
    return {
      songListId: '',
      keyword: '',
      tableData: [],
      multipleSelection: [],
      dialogVisible: false,
      delVisible: false,
      idx: null,
      form: {
        singerName: '',
        songName: ''
      }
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
    this.songListId = this.$route.params.id;
    this.getData();
  },
  methods: {
    getData() {
      listSongDetail(this.songListId).then(res => {
        const requests = res.map(item => songOfSongId(item.songId));
        Promise.all(requests).then(songs => {
          this.tableData = songs;
        });
      });
    },
    submitAdd() {
      if (!this.form.singerName || !this.form.songName) {
        this.notify('歌手名和歌曲名不能为空。', 'warning');
        return;
      }
      const fullName = `${this.form.singerName}-${this.form.songName}`;
      songOfSongName(fullName).then(res => {
        const song = res[0];
        if (!song) {
          this.notify('未找到对应歌曲。', 'warning');
          return;
        }
        const params = new URLSearchParams();
        params.append('songId', song.id);
        params.append('songListId', this.songListId);
        listSongAdd(params).then(addRes => {
          if (addRes.code === 1) {
            this.notify('保存成功', 'success');
            this.dialogVisible = false;
            this.form = { singerName: '', songName: '' };
            this.getData();
          } else {
            this.notify(addRes.msg || '保存失败', 'error');
          }
        });
      });
    },
    deleteRow() {
      const target = this.idx;
      if (!target) {
        return;
      }
      delListSong(target.id, this.songListId).then(res => {
        if (res) {
          this.notify('删除成功', 'success');
          this.getData();
        } else {
          this.notify('删除失败', 'error');
        }
      });
      this.delVisible = false;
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
</style>
