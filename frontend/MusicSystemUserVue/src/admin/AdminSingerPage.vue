<template>
  <div>
    <div class="toolbar">
      <el-input v-model="keyword" clearable placeholder="搜索歌手" class="search-input" />
      <div class="toolbar-actions">
        <el-button class="singer-toolbar-button" type="danger" plain @click="delAll">批量删除</el-button>
        <el-button class="singer-toolbar-button" type="primary" @click="openCreate">添加歌手</el-button>
      </div>
    </div>

    <el-table border :data="filteredData" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="48" />
      <el-table-column label="封面" width="120" align="center">
        <template slot-scope="{ row }">
          <img :src="getUrl(row.pic)" class="thumb" />
          <el-upload
            :action="uploadUrl(row.id)"
            :before-upload="beforeImageUpload"
            :on-success="handleUploadSuccess"
            :show-file-list="false"
          >
            <el-button size="mini">上传</el-button>
          </el-upload>
        </template>
      </el-table-column>
      <el-table-column prop="name" label="歌手名" min-width="140" />
      <el-table-column label="性别" width="100">
        <template slot-scope="{ row }">{{ changeSex(row.sex) }}</template>
      </el-table-column>
      <el-table-column label="生日" width="120">
        <template slot-scope="{ row }">{{ attachBirth(row.birth) }}</template>
      </el-table-column>
      <el-table-column prop="location" label="地区" min-width="120" />
      <el-table-column prop="introduction" label="简介" min-width="240" show-overflow-tooltip />
      <el-table-column label="歌曲管理" width="124" fixed="right" align="center">
        <template slot-scope="{ row }">
          <el-button size="mini" @click="goSongs(row)">歌曲管理</el-button>
        </template>
      </el-table-column>
      <el-table-column label="编辑 / 删除" width="108" fixed="right" align="center">
        <template slot-scope="{ row }">
          <div class="action-buttons">
            <el-button size="mini" type="success" @click="openEdit(row)">编辑</el-button>
            <el-button size="mini" type="danger" @click="handleDelete(row)">删除</el-button>
          </div>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog :title="dialogMode === 'create' ? '添加歌手' : '编辑歌手'" :visible.sync="dialogVisible" width="520px">
      <el-form :model="form" label-width="110px">
        <el-form-item label="封面">
          <div class="cover-field">
            <img :src="coverPreview" class="dialog-thumb" />
            <div class="cover-actions">
              <input
                ref="coverInput"
                type="file"
                accept=".jpg,.jpeg,.png"
                class="cover-input"
                @change="handleCoverChange"
              />
              <el-button size="mini" @click="pickCover">选择图片</el-button>
              <el-button v-if="coverPreviewUrl" size="mini" type="text" @click="clearCover">清除</el-button>
            </div>
          </div>
        </el-form-item>
        <el-form-item label="歌手名"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="性别">
          <el-radio-group v-model="form.sex">
            <el-radio :label="0">女</el-radio>
            <el-radio :label="1">男</el-radio>
            <el-radio :label="2">组合</el-radio>
            <el-radio :label="3">未知</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="生日">
          <el-date-picker v-model="form.birth" type="date" style="width: 100%" />
        </el-form-item>
        <el-form-item label="地区"><el-input v-model="form.location" /></el-form-item>
        <el-form-item label="简介"><el-input v-model="form.introduction" type="textarea" :rows="4" /></el-form-item>
      </el-form>
      <span slot="footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm">保存</el-button>
      </span>
    </el-dialog>

    <el-dialog title="删除歌手" :visible.sync="delVisible" width="320px">
      <span>删除后无法恢复，确认删除吗？</span>
      <span slot="footer">
        <el-button @click="delVisible = false">取消</el-button>
        <el-button type="danger" @click="deleteRow">删除</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import { delSinger, getAllSinger, setSinger, updateSinger } from '@/api/index';
import { adminMixin } from './adminMixin';

const DEFAULT_COVER = '/img/singerPic/1691472337467logo3.jpg';

const emptyForm = () => ({
  id: '',
  name: '',
  sex: 1,
  birth: '',
  location: '',
  introduction: '',
  pic: DEFAULT_COVER,
  picFile: null
});

export default {
  name: 'AdminSingerPage',
  mixins: [adminMixin],
  data() {
    return {
      keyword: '',
      tableData: [],
      multipleSelection: [],
      dialogVisible: false,
      dialogMode: 'create',
      delVisible: false,
      idx: null,
      form: emptyForm(),
      coverPreviewUrl: ''
    };
  },
  computed: {
    coverPreview() {
      return this.coverPreviewUrl || this.getUrl(this.form.pic);
    },
    filteredData() {
      if (!this.keyword) {
        return this.tableData;
      }
      return this.tableData.filter(item => item.name && item.name.includes(this.keyword));
    }
  },
  created() {
    this.getData();
  },
  beforeDestroy() {
    this.revokePreviewUrl();
  },
  methods: {
    getData() {
      getAllSinger().then(res => {
        this.tableData = res;
      });
    },
    uploadUrl(id) {
      return `${this.host}/singer/updateSingerPic?id=${id}`;
    },
    openCreate() {
      this.dialogMode = 'create';
      this.resetForm();
      this.dialogVisible = true;
    },
    openEdit(row) {
      this.dialogMode = 'edit';
      this.revokePreviewUrl();
      this.form = {
        id: row.id,
        name: row.name,
        sex: Number(row.sex),
        birth: this.toDateValue(row.birth),
        location: row.location,
        introduction: row.introduction,
        pic: row.pic || DEFAULT_COVER,
        picFile: null
      };
      this.dialogVisible = true;
    },
    resetForm() {
      this.revokePreviewUrl();
      this.form = emptyForm();
      if (this.$refs.coverInput) {
        this.$refs.coverInput.value = '';
      }
    },
    revokePreviewUrl() {
      if (this.coverPreviewUrl) {
        URL.revokeObjectURL(this.coverPreviewUrl);
        this.coverPreviewUrl = '';
      }
    },
    buildParams() {
      const params = new FormData();
      params.append('name', this.form.name);
      params.append('sex', this.form.sex);
      params.append('birth', this.formatDate(this.form.birth));
      params.append('location', this.form.location || '');
      params.append('introduction', this.form.introduction || '');
      params.append('pic', this.form.pic || DEFAULT_COVER);
      if (this.form.picFile) {
        params.append('file', this.form.picFile);
      }
      return params;
    },
    pickCover() {
      if (this.$refs.coverInput) {
        this.$refs.coverInput.click();
      }
    },
    handleCoverChange(event) {
      const file = event.target.files && event.target.files[0];
      if (!file) {
        return;
      }
      if (!this.beforeImageUpload(file)) {
        event.target.value = '';
        return;
      }
      this.revokePreviewUrl();
      this.form.picFile = file;
      this.coverPreviewUrl = URL.createObjectURL(file);
    },
    clearCover() {
      this.revokePreviewUrl();
      this.form.picFile = null;
      if (this.$refs.coverInput) {
        this.$refs.coverInput.value = '';
      }
    },
    submitForm() {
      if (!this.form.name || !this.form.birth) {
        this.notify('歌手名和生日不能为空。', 'warning');
        return;
      }
      const params = this.buildParams();
      const request = this.dialogMode === 'create'
        ? setSinger(params)
        : (() => {
            params.append('id', this.form.id);
            return updateSinger(params);
          })();
      request.then(res => {
        if (res.code === 1) {
          this.notify('保存成功', 'success');
          this.dialogVisible = false;
          this.resetForm();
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
      delSinger(typeof target === 'object' ? target.id : target).then(res => {
        if (res) {
          this.notify('删除成功', 'success');
          this.getData();
        } else {
          this.notify('删除失败', 'error');
        }
      });
      this.delVisible = false;
    },
    goSongs(row) {
      this.$router.push({ path: `/admin/singers/${row.id}/songs`, query: { name: row.name } });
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

.search-input {
  max-width: 320px;
}

.toolbar-actions {
  display: flex;
  gap: 12px;
}

.singer-toolbar-button {
  width: 112px;
  font-size: 14px !important;
  font-weight: 600;
}

.action-buttons {
  display: flex;
  flex-direction: column;
  justify-content: center;
  gap: 8px;
  align-items: center;
}

.action-buttons .el-button {
  width: 72px;
  margin-left: 0;
}

.thumb {
  width: 72px;
  height: 72px;
  object-fit: cover;
  border-radius: 8px;
  display: block;
  margin: 0 auto 8px;
}

.cover-field {
  display: flex;
  align-items: center;
  gap: 16px;
}

.dialog-thumb {
  width: 96px;
  height: 96px;
  object-fit: cover;
  border-radius: 12px;
  border: 1px solid rgba(255, 255, 255, 0.12);
}

.cover-actions {
  display: flex;
  align-items: center;
  gap: 8px;
}

.cover-input {
  display: none;
}
</style>
