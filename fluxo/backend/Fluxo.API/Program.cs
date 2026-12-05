using System.Security.Cryptography;
using System.Text;
using Fluxo.Core;
using Fluxo.Infrastructure;
using Microsoft.AspNetCore.Authentication.JwtBearer;
using Microsoft.EntityFrameworkCore;
using Microsoft.IdentityModel.Tokens;
using Microsoft.OpenApi.Models;
using Oracle.EntityFrameworkCore;

var builder = WebApplication.CreateBuilder(args);
var requiresHttpsCertificate = !builder.Environment.IsDevelopment()
    && !builder.Environment.IsEnvironment("Testing");
if (requiresHttpsCertificate)
{
    var certificatePath = builder.Configuration["Kestrel:Certificates:Default:Path"];
    if (string.IsNullOrWhiteSpace(certificatePath))
        throw new InvalidOperationException(
            "Configure Kestrel:Certificates:Default:Path (environment variable Kestrel__Certificates__Default__Path) with the deployment PFX path."
        );

    var resolvedCertificatePath = Path.GetFullPath(certificatePath);
    if (!File.Exists(resolvedCertificatePath))
        throw new InvalidOperationException(
            $"The Kestrel HTTPS certificate file was not found: {resolvedCertificatePath}"
        );
}
builder.Services.AddControllers();
builder.Services.AddEndpointsApiExplorer();
builder.Services.AddSwaggerGen(o =>
{
    o.SwaggerDoc(
        "v1",
        new()
        {
            Title = "Fluxo API",
            Version = "v1",
            Description = "API da plataforma CitizenTech Fluxo.",
        }
    );
    o.AddSecurityDefinition(
        "Bearer",
        new()
        {
            Name = "Authorization",
            Type = SecuritySchemeType.Http,
            Scheme = "bearer",
            BearerFormat = "JWT",
            In = ParameterLocation.Header,
            Description = "Informe o token JWT.",
        }
    );
    o.AddSecurityRequirement(
        new()
        {
            {
                new OpenApiSecurityScheme
                {
                    Reference = new() { Type = ReferenceType.SecurityScheme, Id = "Bearer" },
                },
                Array.Empty<string>()
            },
        }
    );
});
var jwtKey =
    builder.Configuration["Jwt:Key"]
    ?? throw new InvalidOperationException(
        "Configure Jwt:Key (User Secrets ou variável de ambiente Jwt__Key)."
    );
if (Encoding.UTF8.GetByteCount(jwtKey) < 32)
    throw new InvalidOperationException("Jwt:Key deve ter pelo menos 32 bytes UTF-8.");

var sensorApiKey =
    builder.Configuration["Sensor:ApiKey"]
    ?? throw new InvalidOperationException("Configure Sensor:ApiKey (variavel Sensor__ApiKey).");
if (Encoding.UTF8.GetByteCount(sensorApiKey) < 32)
    throw new InvalidOperationException("Sensor:ApiKey deve ter pelo menos 32 bytes UTF-8.");

var connection =
    builder.Configuration.GetConnectionString("Oracle")
    ?? throw new InvalidOperationException("Configure ConnectionStrings:Oracle.");
if (!builder.Environment.IsEnvironment("Testing"))
    builder.Services.AddDbContext<FluxoDbContext>(o =>
        o.UseOracle(
            connection,
            oracle => oracle.UseOracleSQLCompatibility(OracleSQLCompatibility.DatabaseVersion19)
        )
    );
builder.Services.AddScoped<IFluxoRepository, FluxoRepository>();
builder.Services.AddScoped<IAuthService, AuthService>();
builder.Services.AddScoped<IAtendimentoService, AtendimentoService>();
builder.Services.AddScoped<ISensorService, SensorService>();
builder
    .Services.AddAuthentication(JwtBearerDefaults.AuthenticationScheme)
    .AddJwtBearer(o =>
        o.TokenValidationParameters = new()
        {
            ValidateIssuer = true,
            ValidIssuer = builder.Configuration["Jwt:Issuer"] ?? "Fluxo",
            ValidateAudience = true,
            ValidAudience = builder.Configuration["Jwt:Audience"] ?? "FluxoApp",
            ValidateIssuerSigningKey = true,
            IssuerSigningKey = new SymmetricSecurityKey(Encoding.UTF8.GetBytes(jwtKey)),
            ValidateLifetime = true,
            ClockSkew = TimeSpan.FromSeconds(30),
        }
    );
builder.Services.AddAuthorization();
var app = builder.Build();
if (!builder.Environment.IsDevelopment() && !builder.Environment.IsEnvironment("Testing"))
{
    app.UseHsts();
    app.UseHttpsRedirection();
}
app.UseSwagger();
app.UseSwaggerUI();
app.UseAuthentication();
app.UseAuthorization();
app.MapControllers();
app.Run();

public partial class Program { }
