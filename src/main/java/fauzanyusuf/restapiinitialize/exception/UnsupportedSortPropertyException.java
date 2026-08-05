package fauzanyusuf.restapiinitialize.exception;

import java.util.List;

public class UnsupportedSortPropertyException extends RuntimeException {

  public UnsupportedSortPropertyException(
      String resource, String property, List<String> allowedProperties) {
    super(
        "Unsupported sort property '"
            + property
            + "' for "
            + resource
            + ". Allowed sort properties: "
            + String.join(", ", allowedProperties));
  }
}
