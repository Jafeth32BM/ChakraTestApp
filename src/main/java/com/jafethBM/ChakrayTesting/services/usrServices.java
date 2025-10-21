package com.jafethBM.ChakrayTesting.services;

import com.jafethBM.ChakrayTesting.modelo.usuario;
import com.jafethBM.ChakrayTesting.modelo.direccion;

import org.springframework.stereotype.Service;

import java.security.spec.KeySpec;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service

public class usrServices {
    private final EncriptarAE256 encriptarAE256;

    public usrServices(EncriptarAE256 encriptarAE256) {
        this.encriptarAE256 = encriptarAE256;
    }

    // Modelado de datos (interface de usuario)
    private static final List<usuario> usuarios = new ArrayList<>(Arrays.asList(
            new usuario(
                    UUID.randomUUID(),
                    "josephan@mail.com",
                    "Josephan Badillo",
                    "+52 55 31811 1201",
                    "T+/OesNWjaO5QW+mDZluug==", // HELLO_WORLD123
                    "BAMJ960725TD0",
                    "01-01-2023 00:00:00",
                    Arrays.asList(
                            new direccion(1L, "workaddress", "Industry No. 1", "NY"),
                            new direccion(2L, "homeaddres", "Gardens No. 1", "MX"))),
            new usuario(
                    UUID.randomUUID(),
                    "alberto01@mail.com",
                    "Alberto Bonilla",
                    "+52 55 1234 5678",
                    "T+/OesNWjaO5QW+mDZluug==", // HELLO_WORLD123
                    "BOLA941230A01",
                    "01-01-2024 00:00:00",
                    Arrays.asList(
                            new direccion(3L, "workaddress", "City Zone No. 123", "AR"),
                            new direccion(4L, "homeaddres", "Pacific No. 87", "UR"))),
            new usuario(
                    UUID.randomUUID(),
                    "bernardo02@mail.com",
                    "Bernardo Cruz",
                    "+52 55 4321 8765",
                    "T+/OesNWjaO5QW+mDZluug==", // HELLO_WORLD123
                    "CRBE850101HDF",
                    "01-01-2025 00:00:00",
                    Arrays.asList(
                            new direccion(5L, "workaddress", "Galerys Plaza", "JP"),
                            new direccion(6L, "homeaddres", "Tokyo", "JP")))

    ));

    // Encriptar contraseñla
    public String hashPassword(String password) {
        return encriptarAE256.getAES(password);
    }

    // Eliminar password del RESPONSE
    public usuario removePassword(usuario usuario) {
        return new usuario(usuario.getId(), usuario.getEmail(), usuario.getName(), usuario.getPhone(),
                null, usuario.getTax_id(), usuario.getCreated_at(), usuario.getAddresses());
    }

    // Login
    public Optional<usuario> authenticate(String taxId, String password) {
        // 1. Buscar tax_id
        Optional<usuario> usuarioOptional = usuarios.stream()
                .filter(usuario -> usuario.getTax_id().equalsIgnoreCase(taxId))
                .findFirst();

        if (usuarioOptional.isPresent()) {
            usuario usuario = usuarioOptional.get();

            // 2. Hashea la contraseña ingresada
            String hashedInput = hashPassword(password);

            // 3. Compara el hash de entrada con el hash guardado
            if (hashedInput.equals(usuario.getPassword())) {
                return Optional.of(removePassword(usuario));
            }
        }

        return Optional.empty();
    }

    // Configuracion de fecha y hora a Madagascar
    public String getCurrentTimestamp() {
        ZoneId madagascarZone = ZoneId.of("Indian/Antananarivo");
        LocalDateTime now = LocalDateTime.now(madagascarZone);
        // Formato dd-mm-yyyy HH:mm
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");
        return now.format(formatter);
    }

    // Validacion de RFC
    public boolean validateTaxId(String taxId) {
        Pattern pattern = Pattern
                .compile("^[A-Z&Ñ]{3,4}[0-9]{2}(0[1-9]|1[012])(0[1-9]|[12][0-9]|3[01])[A-Z0-9]{2}[0-9A]$");// Patron
                                                                                                           // para RFC
        Matcher matcher = pattern.matcher(taxId.toUpperCase());// Compara el taxId con el patron todo en MAYUSCULAS
        return matcher.matches(); // Regresa true si coincide, false si no
    }

    // Verificar si el RFC como unico en la lista de usuarios
    public boolean isTaxIdUnique(String taxId, UUID currentId) {
        return usuarios.stream()
                .noneMatch(
                        usuario -> usuario.getTax_id().equalsIgnoreCase(taxId) && !usuario.getId().equals(currentId));
    }

    // ===== Operaciones CRUD =====

    // GET /usuario
    public List<usuario> findAllusuarios(String sortedBy, String filter) {
        List<usuario> result = new ArrayList<>(usuarios);

        // 1. Aplicar Filtro
        if (filter != null && !filter.isEmpty()) {
            String[] parts = filter.split("\\+");
            if (parts.length == 3) {
                String attribute = parts[0];
                String operator = parts[1];
                String value = parts[2];

                result = result.stream()
                        .filter(usuario -> {
                            // Filtrado segun atributo y operador
                            String attrValue = getAttributeValue(usuario, attribute);
                            if (attrValue == null)
                                return false;

                            return switch (operator) {
                                case "co" -> attrValue.contains(value); // Contains
                                case "eq" -> attrValue.equals(value); // Equals
                                case "sw" -> attrValue.startsWith(value); // Starts with
                                case "ew" -> attrValue.endsWith(value); // Ends with
                                default -> true;
                            };
                        })
                        .collect(Collectors.toList());
            }
        }

        // 2. Ordenar
        if (sortedBy != null && !sortedBy.isEmpty()) {
            result.sort((u1, u2) -> {
                String val1 = getAttributeValue(u1, sortedBy);
                String val2 = getAttributeValue(u2, sortedBy);
                if (val1 == null || val2 == null)
                    return 0;
                return val1.compareTo(val2);
            });
        }

        // 3. Eliminar contraseñas antes de retornar
        return result.stream()
                .map(this::removePassword)
                .collect(Collectors.toList());
    }

    // Obtener valor del usuario
    private String getAttributeValue(usuario usuario, String attribute) {
        return switch (attribute) {
            case "id" -> usuario.getId().toString();
            case "email" -> usuario.getEmail();
            case "name" -> usuario.getName();
            case "phone" -> usuario.getPhone();
            case "tax_id" -> usuario.getTax_id();
            case "created_at" -> usuario.getCreated_at();
            default -> null;
        };
    }

    // POST /usuario Registro de un nuevoi usuario
    public usuario createusuario(usuario usuario) throws IllegalArgumentException {
        // Validación de tax_id único y formato RFC
        if (!validateTaxId(usuario.getTax_id())) {
            throw new IllegalArgumentException("Invalid tax_id format (RFC).");
        }
        if (!isTaxIdUnique(usuario.getTax_id(), null)) {
            throw new IllegalArgumentException("Tax_id must be unique.");
        }
        // Creación del nuevo usuario
        usuario.setId(UUID.randomUUID());
        usuario.setPassword(hashPassword(usuario.getPassword()));
        usuario.setCreated_at(getCurrentTimestamp());

        usuarios.add(usuario);
        return removePassword(usuario);
    }

    // PATCH /usuario/{id} - Actualizar Usuario con ID
    public Optional<usuario> updateusuario(UUID id, usuario updatedusuario) {
        // Contar total de usuarios con el ID proporcionado
        for (int i = 0; i < usuarios.size(); i++) {
            usuario existingusuario = usuarios.get(i);
            if (existingusuario.getId().equals(id)) {
                // Si no hay valor en el campo se deja valor null
                if (updatedusuario.getEmail() != null)
                    existingusuario.setEmail(updatedusuario.getEmail());
                if (updatedusuario.getName() != null)
                    existingusuario.setName(updatedusuario.getName());

                // SI el RFC es unico actualiza los datos sino lanza error
                if (updatedusuario.getTax_id() != null
                        && !updatedusuario.getTax_id().equals(existingusuario.getTax_id())) {
                    if (!isTaxIdUnique(updatedusuario.getTax_id(), id)) {
                        throw new IllegalArgumentException("Tax_id update failed: must be unique.");
                    }
                    existingusuario.setTax_id(updatedusuario.getTax_id());
                }

                return Optional.of(removePassword(existingusuario));
            }
        }
        return Optional.empty();
    }

    // DELETE /usuario/{id} Elimina al usuario con ID especifico
    public boolean deleteusuario(UUID id) {
        return usuarios.removeIf(usuario -> usuario.getId().equals(id));
    }

}