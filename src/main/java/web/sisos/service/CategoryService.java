package web.sisos.service;

import java.util.List;

import org.springframework.data.domain.Example;
import org.springframework.data.domain.ExampleMatcher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import web.sisos.common.enums.Status;
import web.sisos.common.exception.BusinessRuleException;
import web.sisos.common.exception.EntidadeNaoEncontradaException;
import web.sisos.dto.category.CategoryCreateRequest;
import web.sisos.dto.category.CategoryResponse;
import web.sisos.dto.category.CategorySearchRequest;
import web.sisos.dto.category.CategoryUpdateRequest;
import web.sisos.model.Category;
import web.sisos.repository.CategoryRepository;
import web.sisos.repository.ServiceProviderRepository;

@Service
@Transactional(readOnly = true)
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final ServiceProviderRepository serviceProviderRepository;

    public CategoryService(CategoryRepository categoryRepository,
            ServiceProviderRepository serviceProviderRepository) {
        this.categoryRepository = categoryRepository;
        this.serviceProviderRepository = serviceProviderRepository;
    }

    public Page<CategoryResponse> search(CategorySearchRequest request, Pageable pageable) {
        if (request.isEmpty()) {
            return categoryRepository.findAllByStatus(Status.ATIVO, pageable)
                    .map(this::toResponse);
        }

        Category categoryFilter = toEntity(request);
        categoryFilter.setStatus(Status.ATIVO);
        ExampleMatcher matcher = ExampleMatcher.matching()
                .withIgnoreNullValues()
                .withIgnoreCase()
                .withStringMatcher(ExampleMatcher.StringMatcher.CONTAINING);

        return categoryRepository.findAll(Example.of(categoryFilter, matcher), pageable)
                .map(this::toResponse);
    }

    public List<CategoryResponse> findAllActive() {
        return categoryRepository.findAllByStatusOrderByNameAsc(Status.ATIVO)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public void save(CategoryCreateRequest request) {
        Category category = toEntity(request);
        category.setStatus(Status.ATIVO);
        categoryRepository.save(category);
    }

    public CategoryUpdateRequest findForEdit(Long id) {
        Category category = categoryRepository.findByIdAndStatus(id, Status.ATIVO)
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Categoria não encontrada"));
        return toUpdateRequest(category);
    }

    @Transactional
    public void update(Long id, CategoryUpdateRequest request) {
        Category category = categoryRepository.findByIdAndStatus(id, Status.ATIVO)
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Categoria não encontrada"));
        category.setName(request.name());
        category.setDescription(request.description());
        categoryRepository.save(category);
    }

    @Transactional
    public void remove(Long id) {
        Category category = categoryRepository.findByIdAndStatus(id, Status.ATIVO)
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Categoria não encontrada"));
        if (serviceProviderRepository.existsByCategoryIdAndStatus(id, Status.ATIVO)) {
            throw new BusinessRuleException("Não é possível remover uma categoria com prestadores ativos");
        }
        category.setStatus(Status.INATIVO);
        categoryRepository.save(category);
    }

    private Category toEntity(CategorySearchRequest request) {
        Category category = new Category();
        category.setId(request.id());
        category.setName(request.name());
        category.setDescription(request.description());
        return category;
    }

    private Category toEntity(CategoryCreateRequest request) {
        Category category = new Category();
        category.setName(request.name());
        category.setDescription(request.description());
        return category;
    }

    private CategoryUpdateRequest toUpdateRequest(Category category) {
        return new CategoryUpdateRequest(category.getName(), category.getDescription());
    }

    private CategoryResponse toResponse(Category category) {
        return new CategoryResponse(category.getId(), category.getName(), category.getDescription());
    }

}
