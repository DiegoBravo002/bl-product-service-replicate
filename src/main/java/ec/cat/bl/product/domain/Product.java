package ec.cat.bl.product.domain;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class Product {

    public interface OnCreate {
    }

    private static final String UUID_REGEX =
            "^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$";

    @NotBlank(groups = OnCreate.class, message = "es obligatorio")
    @Pattern(regexp = UUID_REGEX, groups = OnCreate.class, message = "debe tener formato UUID válido")
    private String id;

    @NotBlank(message = "es obligatorio")
    @Size(max = 100, message = "debe tener entre 1 y 100 caracteres")
    private String nombre;

    @Size(max = 500, message = "debe tener máximo 500 caracteres")
    private String descripcion;

    @NotNull(message = "es obligatorio")
    @Positive(message = "debe ser mayor que 0")
    @Digits(integer = 10, fraction = 2, message = "debe tener máximo 10 dígitos enteros y 2 decimales")
    private BigDecimal precio;

    @NotNull(message = "es obligatorio")
    @PositiveOrZero(message = "debe ser mayor o igual a 0")
    private Integer stock;

}
