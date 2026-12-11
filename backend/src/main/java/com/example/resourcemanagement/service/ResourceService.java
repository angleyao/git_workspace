package com.example.resourcemanagement.service;

import com.example.resourcemanagement.dto.CategoryStatistic;
import com.example.resourcemanagement.dto.ResourceRequest;
import com.example.resourcemanagement.dto.ResourceStatistics;
import com.example.resourcemanagement.exception.DuplicateResourceCodeException;
import com.example.resourcemanagement.exception.ResourceNotFoundException;
import com.example.resourcemanagement.model.Resource;
import com.example.resourcemanagement.model.ResourceStatus;
import com.example.resourcemanagement.repository.ResourceRepository;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@Transactional(readOnly = true)
public class ResourceService {

    private final ResourceRepository resourceRepository;

    public ResourceService(ResourceRepository resourceRepository) {
        this.resourceRepository = resourceRepository;
    }

    public Page<Resource> search(String keyword, String category, ResourceStatus status, Pageable pageable) {
        Specification<Resource> specification = Specification.where(null);

        if (StringUtils.hasText(keyword)) {
            String pattern = "%" + keyword.trim().toLowerCase(Locale.ROOT) + "%";
            specification = specification.and((root, query, builder) -> builder.or(
                    builder.like(builder.lower(root.get("code")), pattern),
                    builder.like(builder.lower(root.get("name")), pattern),
                    builder.like(builder.lower(root.get("owner")), pattern),
                    builder.like(builder.lower(root.get("location")), pattern)));
        }
        if (StringUtils.hasText(category)) {
            specification = specification.and((root, query, builder) ->
                    builder.equal(root.get("category"), category));
        }
        if (status != null) {
            specification = specification.and((root, query, builder) ->
                    builder.equal(root.get("status"), status));
        }

        return resourceRepository.findAll(specification, pageable);
    }

    public Resource get(Long id) {
        return resourceRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException(id));
    }

    @Transactional
    public Resource create(ResourceRequest request) {
        String code = normalizeCode(request.getCode());
        if (resourceRepository.existsByCodeIgnoreCase(code)) {
            throw new DuplicateResourceCodeException(code);
        }
        Resource resource = new Resource();
        copyFields(request, resource);
        return resourceRepository.save(resource);
    }

    @Transactional
    public Resource update(Long id, ResourceRequest request) {
        Resource resource = get(id);
        String code = normalizeCode(request.getCode());
        if (resourceRepository.existsByCodeIgnoreCaseAndIdNot(code, id)) {
            throw new DuplicateResourceCodeException(code);
        }
        copyFields(request, resource);
        return resourceRepository.save(resource);
    }

    @Transactional
    public void delete(Long id) {
        resourceRepository.delete(get(id));
    }

    public ResourceStatistics getStatistics() {
        List<CategoryStatistic> categories = resourceRepository.countByCategory().stream()
                .map(row -> new CategoryStatistic((String) row[0], (Long) row[1]))
                .collect(Collectors.toList());
        return new ResourceStatistics(
                resourceRepository.count(),
                resourceRepository.sumQuantity(),
                resourceRepository.countByStatus(ResourceStatus.AVAILABLE),
                resourceRepository.countByStatus(ResourceStatus.IN_USE),
                resourceRepository.countByStatus(ResourceStatus.MAINTENANCE),
                categories);
    }

    private void copyFields(ResourceRequest request, Resource resource) {
        resource.setCode(normalizeCode(request.getCode()));
        resource.setName(request.getName().trim());
        resource.setCategory(request.getCategory().trim());
        resource.setQuantity(request.getQuantity());
        resource.setStatus(request.getStatus());
        resource.setOwner(request.getOwner().trim());
        resource.setLocation(request.getLocation().trim());
        resource.setDescription(request.getDescription() == null ? null : request.getDescription().trim());
    }

    private String normalizeCode(String code) {
        return code.trim().toUpperCase(Locale.ROOT);
    }
}
