package dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginRequest {
  @NotBlank(message = "o campo 'email' é obrigatório")
  private String email;
  @NotBlank(message = "o campo 'senha' é obrigatório")
  private String senha;
}
