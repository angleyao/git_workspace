<template>
  <el-tag :type="meta.type" size="mini" effect="light" class="status-tag">
    <span class="status-dot" :class="`dot-${status.toLowerCase()}`"></span>{{ meta.label }}
  </el-tag>
</template>

<script>
import { getStatus } from '../constants/resource';

export default {
  name: 'StatusTag',
  props: {
    status: {
      type: String,
      required: true
    }
  },
  computed: {
    meta() {
      return getStatus(this.status);
    }
  }
};
</script>

<style scoped>
.status-tag {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  height: 25px;
  padding: 0 9px;
  border-radius: 6px;
  font-size: 11px;
}

.status-dot {
  width: 5px;
  height: 5px;
  border-radius: 50%;
  background: currentColor;
}

.dot-available {
  color: #3a9b76;
}

.dot-in_use {
  color: #d8953c;
}

.dot-maintenance {
  color: #d36a6a;
}

.dot-retired {
  color: #8c9995;
}
</style>
