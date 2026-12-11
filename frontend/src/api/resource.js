import request from './request';

export function getResources(params) {
  return request.get('/resources', { params });
}

export function getResource(id) {
  return request.get(`/resources/${id}`);
}

export function createResource(data) {
  return request.post('/resources', data);
}

export function updateResource(id, data) {
  return request.put(`/resources/${id}`, data);
}

export function deleteResource(id) {
  return request.delete(`/resources/${id}`);
}

export function getStatistics() {
  return request.get('/resources/statistics');
}
