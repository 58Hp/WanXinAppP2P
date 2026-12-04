<template>
  <span>
    <svg-icon v-if="icon" :icon-class="icon" />
    <span v-if="title">{{ title }}</span>
  </span>
</template>

<script>
import SvgIcon from '@/components/SvgIcon'

export default {
  name: 'MenuItem',
  components: { SvgIcon },
  props: {
    icon: {
      type: String,
      default: ''
    },
    title: {
      type: String,
      default: ''
    }
  }
}
</script>
