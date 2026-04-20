<template>
  <div>
    <div class="toolbar">
      <el-input v-model="keyword" clearable placeholder="搜索用户名" class="search-input" />
      <div class="toolbar-actions">
        <el-button class="consumer-toolbar-button" type="danger" plain @click="delAll">批量删除</el-button>
        <el-button class="consumer-toolbar-button" type="primary" @click="openCreate">添加用户</el-button>
      </div>
    </div>

    <el-table
      border
      :data="filteredData"
      @selection-change="handleSelectionChange"
    >
      <el-table-column type="selection" width="48" />
      <el-table-column label="头像" width="120" align="center">
        <template slot-scope="{ row }">
          <img :src="getUrl(row.avator)" class="thumb" />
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
      <el-table-column prop="username" label="用户名" min-width="140" />
      <el-table-column label="角色" width="100">
        <template slot-scope="{ row }">{{ changeRole(row.role) }}</template>
      </el-table-column>
      <el-table-column label="性别" width="100">
        <template slot-scope="{ row }">{{ changeSex(row.sex) }}</template>
      </el-table-column>
      <el-table-column prop="phoneNum" label="电话" min-width="140" />
      <el-table-column prop="email" label="邮箱" min-width="220" />
      <el-table-column prop="location" label="地区" min-width="120" />
      <el-table-column label="生日" width="120">
        <template slot-scope="{ row }">{{ attachBirth(row.birth) }}</template>
      </el-table-column>
      <el-table-column prop="introduction" label="签名" min-width="180" show-overflow-tooltip />
      <el-table-column label="操作" width="260" fixed="right">
        <template slot-scope="{ row }">
          <el-button size="mini" @click="goCollect(row.id)">收藏</el-button>
          <el-button size="mini" type="success" @click="openEdit(row)">编辑</el-button>
          <el-button size="mini" type="danger" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog :title="dialogMode === 'create' ? '添加用户' : '编辑用户'" :visible.sync="dialogVisible" width="520px">
      <el-form :model="form" label-width="110px">
        <el-form-item label="用户名"><el-input v-model="form.username" /></el-form-item>
        <el-form-item :label="dialogMode === 'create' ? '密码' : '新密码'">
          <el-input
            v-model="form.password"
            type="password"
            :placeholder="dialogMode === 'create' ? '请输入密码' : '留空则不修改密码'"
          />
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="form.role" style="width: 100%">
            <el-option label="用户" :value="0" />
            <el-option label="管理员" :value="1" />
          </el-select>
        </el-form-item>
        <el-form-item label="性别">
          <el-radio-group v-model="form.sex">
            <el-radio :label="0">女</el-radio>
            <el-radio :label="1">男</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="电话"><el-input v-model="form.phoneNum" /></el-form-item>
        <el-form-item label="邮箱"><el-input v-model="form.email" /></el-form-item>
        <el-form-item label="生日">
          <el-date-picker v-model="form.birth" type="date" style="width: 100%" />
        </el-form-item>
        <el-form-item label="地区"><el-input v-model="form.location" /></el-form-item>
        <el-form-item label="签名"><el-input v-model="form.introduction" type="textarea" :rows="3" /></el-form-item>
      </el-form>
      <span slot="footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm">保存</el-button>
      </span>
    </el-dialog>

    <el-dialog title="删除用户" :visible.sync="delVisible" width="320px">
      <span>删除后无法恢复，确认删除吗？</span>
      <span slot="footer">
        <el-button @click="delVisible = false">取消</el-button>
        <el-button type="danger" @click="deleteRow">删除</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import { delConsumer, getAllConsumer, setConsumer, updateConsumer } from '@/api/index';
import { adminMixin } from './adminMixin';

const emptyForm = () => ({
  id: '',
  username: '',
  password: '',
  role: 0,
  sex: 1,
  phoneNum: '',
  email: '',
  birth: '',
  introduction: '',
  location: ''
});

export default {
  name: 'AdminConsumerPage',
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
      form: emptyForm()
    };
  },
  computed: {
    filteredData() {
      if (!this.keyword) {
        return this.tableData;
      }
      return this.tableData.filter(item => item.username && item.username.includes(this.keyword));
    }
  },
  created() {
    this.getData();
  },
  methods: {
    getData() {
      getAllConsumer().then(res => {
        this.tableData = res;
      });
    },
    uploadUrl(id) {
      return `${this.host}/consumer/updateConsumerPic?id=${id}`;
    },
    openCreate() {
      this.dialogMode = 'create';
      this.form = emptyForm();
      this.dialogVisible = true;
    },
    openEdit(row) {
      this.dialogMode = 'edit';
      this.form = {
        id: row.id,
        username: row.username || '',
        password: '',
        role: Number(row.role || 0),
        sex: Number(row.sex || 0),
        phoneNum: row.phoneNum || '',
        email: row.email || '',
        birth: this.toDateValue(row.birth),
        introduction: row.introduction || '',
        location: row.location || ''
      };
      this.dialogVisible = true;
    },
    buildParams() {
      const params = new URLSearchParams();
      params.append('username', this.form.username);
      if (this.form.password && this.form.password.trim()) {
        params.append('password', this.form.password.trim());
      }
      params.append('role', this.form.role);
      params.append('sex', this.form.sex);
      params.append('phoneNum', this.form.phoneNum);
      params.append('email', this.form.email);
      params.append('birth', this.formatDate(this.form.birth));
      params.append('introduction', this.form.introduction);
      params.append('location', this.form.location);
      return params;
    },
    submitForm() {
      if (!this.form.username || !this.form.birth) {
        this.notify('用户名和生日不能为空', 'warning');
        return;
      }
      if (this.dialogMode === 'create' && (!this.form.password || !this.form.password.trim())) {
        this.notify('新增用户时必须填写密码', 'warning');
        return;
      }
      const params = this.buildParams();
      const request = this.dialogMode === 'create'
        ? (() => {
            params.append('avator', '/img/user.jpg');
            return setConsumer(params);
          })()
        : (() => {
            params.append('id', this.form.id);
            return updateConsumer(params);
          })();
      request.then(res => {
        if (res.code === 1) {
          this.notify('保存成功', 'success');
          this.dialogVisible = false;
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
      delConsumer(typeof target === 'object' ? target.id : target).then(res => {
        if (res) {
          this.notify('删除成功', 'success');
          this.getData();
        } else {
          this.notify('删除失败', 'error');
        }
      });
      this.delVisible = false;
    },
    goCollect(id) {
      this.$router.push(`/admin/consumers/${id}/collects`);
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

.consumer-toolbar-button {
  width: 112px;
  font-size: 14px !important;
  font-weight: 600;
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
