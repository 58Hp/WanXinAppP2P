export default {
  computed: {
    device() {
      return this.$store.state.app.device
    }
  },
  mounted() {
    // Element Plus 的 el-sub-menu 已修复 iOS 点击触发 mouseleave 的问题，无需额外处理
    // this.fixBugIniOS()
  },
  methods: {
    fixBugIniOS() {
      // no-op（Element Plus 不再暴露 handleMouseleave）
    }
  }
}
