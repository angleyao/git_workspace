export const STATUS_OPTIONS = [
  { value: 'AVAILABLE', label: '可用', type: 'success' },
  { value: 'IN_USE', label: '使用中', type: 'warning' },
  { value: 'MAINTENANCE', label: '维护中', type: 'danger' },
  { value: 'RETIRED', label: '已报废', type: 'info' }
];

export function getStatus(status) {
  return STATUS_OPTIONS.find(option => option.value === status) || {
    label: status || '未知',
    type: 'info'
  };
}

export function formatDateTime(value) {
  if (!value) return '—';
  return value.replace('T', ' ').slice(0, 16);
}
