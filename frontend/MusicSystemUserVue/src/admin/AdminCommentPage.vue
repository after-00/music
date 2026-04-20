<template>
  <div>
    <div class="toolbar">
      <div>
        <h2>评论管理</h2>
        <p>歌单 {{ songListId }} 的评论记录。</p>
      </div>
      <div class="toolbar-actions">
        <el-input v-model="keyword" clearable placeholder="搜索评论" class="search-input" />
        <el-button type="danger" plain @click="delAll">批量删除</el-button>
      </div>
    </div>

    <el-table border :data="filteredData" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="48" />
      <el-table-column prop="userName" label="用户" width="160" />
      <el-table-column prop="content" label="内容" min-width="280" />
      <el-table-column label="操作" width="120">
        <template slot-scope="{ row }">
          <el-button size="mini" type="danger" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog title="删除评论" :visible.sync="delVisible" width="320px">
      <span>删除后无法恢复，确认删除吗？</span>
      <span slot="footer">
        <el-button @click="delVisible = false">取消</el-button>
        <el-button type="danger" @click="deleteRow">删除</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import { deleteComment, getCommentOfSongListId, getUserOfId } from '@/api/index';
import { adminMixin } from './adminMixin';

export default {
  name: 'AdminCommentPage',
  mixins: [adminMixin],
  data() {
    return {
      songListId: '',
      keyword: '',
      tableData: [],
      multipleSelection: [],
      delVisible: false,
      idx: null
    };
  },
  computed: {
    filteredData() {
      if (!this.keyword) {
        return this.tableData;
      }
      return this.tableData.filter(item => {
        return (item.userName && item.userName.includes(this.keyword))
          || (item.content && item.content.includes(this.keyword));
      });
    }
  },
  created() {
    this.songListId = this.$route.params.id;
    this.getData();
  },
  methods: {
    getData() {
      getCommentOfSongListId(this.songListId).then(res => {
        const requests = res.map(item => {
          return getUserOfId(item.userId).then(user => ({
            ...item,
            userName: user.username
          }));
        });
        Promise.all(requests).then(rows => {
          this.tableData = rows;
        });
      });
    },
    deleteRow() {
      const target = this.idx;
      if (!target) {
        return;
      }
      deleteComment(target.id).then(res => {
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
