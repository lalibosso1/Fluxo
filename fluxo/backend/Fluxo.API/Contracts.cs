using System.ComponentModel.DataAnnotations;
using System.Text;

namespace Fluxo.API;

public sealed class MaxUtf8ByteLengthAttribute(int maxBytes) : ValidationAttribute
{
    public override bool IsValid(object? value) =>
        value is null || value is string text && Encoding.UTF8.GetByteCount(text) <= maxBytes;
}

public sealed record RegisterRequest(
    [Required, StringLength(120, MinimumLength = 2),
     RegularExpression(@"^[\p{L}\p{M}][\p{L}\p{M} '\-]{0,118}[\p{L}\p{M}]$",
         ErrorMessage = "Informe um nome com letras, espacos, apostrofos ou hifens.")]
    string Nome,
    [Required, EmailAddress, StringLength(180)] string Email,
    [Required, MinLength(8), StringLength(72), MaxUtf8ByteLength(72,
        ErrorMessage = "A senha pode ocupar no maximo 72 bytes em UTF-8.")]
    string Senha
);

public sealed record LoginRequest(
    [Required, EmailAddress] string Email,
    [Required, StringLength(72), MaxUtf8ByteLength(72,
        ErrorMessage = "A senha pode ocupar no maximo 72 bytes em UTF-8.")]
    string Senha
);

public sealed record AtendimentoRequest([Range(1, int.MaxValue)] int UnidadeServicoId);

public sealed record LeituraRequest(
    [Required, StringLength(60),
     RegularExpression(@"^[A-Za-z0-9._-]+$", ErrorMessage = "Identificador de hardware invalido.")]
    string IdentificadorHardware,
    [Range(typeof(decimal), "0", "999999")] decimal ValorMedido,
    [Required, StringLength(20),
     RegularExpression(@"^[\p{L}\p{M}0-9%/\u00B0 ._-]+$", ErrorMessage = "Unidade de medida invalida.")]
    string UnidadeMedida
);
