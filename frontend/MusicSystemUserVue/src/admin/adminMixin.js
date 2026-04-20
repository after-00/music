export const adminMixin = {
  computed: {
    host() {
      return this.$store.state.configure.HOST;
    }
  },
  methods: {
    notify(title, type = 'success') {
      this.$notify({ title, type });
    },
    getUrl(url) {
      return url ? `${this.host}${url}` : `${this.host}/img/user.jpg`;
    },
    changeSex(value) {
      const map = {
        0: '女',
        1: '男',
        2: '组合',
        3: '未知'
      };
      return map[value] || value;
    },
    changeRole(value) {
      return Number(value) === 1 ? '管理员' : '用户';
    },
    attachBirth(value) {
      return value ? String(value).slice(0, 10) : '';
    },
    toDateValue(value) {
      return value ? new Date(value) : '';
    },
    formatDate(value) {
      if (!value) {
        return '';
      }
      const date = new Date(value);
      const month = `${date.getMonth() + 1}`.padStart(2, '0');
      const day = `${date.getDate()}`.padStart(2, '0');
      return `${date.getFullYear()}-${month}-${day}`;
    },
    beforeImageUpload(file) {
      const isImage = file.type === 'image/jpeg' || file.type === 'image/png';
      const isLt2M = file.size / 1024 / 1024 < 2;
      if (!isImage) {
        this.$message.error('只支持 JPG/PNG 图片。');
        return false;
      }
      if (!isLt2M) {
        this.$message.error('图片大小不能超过 2MB。');
        return false;
      }
      return true;
    },
    handleUploadSuccess(res) {
      if (res.code === 1) {
        this.getData();
        this.notify('上传成功', 'success');
      } else {
        this.notify(res.msg || '上传失败', 'error');
      }
    },
    handleDelete(row) {
      this.idx = row;
      this.delVisible = true;
    },
    handleSelectionChange(rows) {
      this.multipleSelection = rows;
    },
    delAll() {
      this.multipleSelection.forEach(item => {
        this.idx = item;
        this.deleteRow();
      });
      this.multipleSelection = [];
    }
  }
};
