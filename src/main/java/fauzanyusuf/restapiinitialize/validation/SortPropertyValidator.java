package fauzanyusuf.restapiinitialize.validation;

import fauzanyusuf.restapiinitialize.exception.UnsupportedSortPropertyException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.metamodel.Attribute;
import jakarta.persistence.metamodel.EntityType;
import jakarta.persistence.metamodel.ManagedType;
import jakarta.persistence.metamodel.SingularAttribute;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

@Component
public class SortPropertyValidator {

  private final EntityManager entityManager;

  public SortPropertyValidator(EntityManager entityManager) {
    this.entityManager = entityManager;
  }

  public void validate(Pageable pageable, Class<?> entityClass, String resource) {
    if (pageable.isUnpaged()) {
      return;
    }

    EntityType<?> rootEntity = entityManager.getMetamodel().entity(entityClass);
    List<String> rootProperties =
        rootEntity.getAttributes().stream().map(Attribute::getName).sorted().toList();

    for (Sort.Order sortOrder : pageable.getSort()) {
      validatePath(
          rootEntity,
          sortOrder.getProperty().split("\\."),
          0,
          resource,
          rootProperties,
          sortOrder.getProperty());
    }
  }

  private void validatePath(
      ManagedType<?> type,
      String[] segments,
      int index,
      String resource,
      List<String> rootProperties,
      String fullProperty) {
    Attribute<?, ?> attribute =
        type.getAttributes().stream()
            .filter(a -> a.getName().equals(segments[index]))
            .findFirst()
            .orElseThrow(
                () -> new UnsupportedSortPropertyException(resource, fullProperty, rootProperties));

    if (index == segments.length - 1) {
      return;
    }

    if (!(attribute instanceof SingularAttribute<?, ?> singular)
        || !(singular.getType() instanceof ManagedType<?> nestedType)) {
      throw new UnsupportedSortPropertyException(resource, fullProperty, rootProperties);
    }

    validatePath(nestedType, segments, index + 1, resource, rootProperties, fullProperty);
  }
}
