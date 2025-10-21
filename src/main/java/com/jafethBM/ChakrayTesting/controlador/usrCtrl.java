package com.jafethBM.ChakrayTesting.controlador;

import com.jafethBM.ChakrayTesting.modelo.usuario;
import com.jafethBM.ChakrayTesting.services.usrServices;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/users")
public class usrCtrl {

    private final usrServices usuarioService;

    public usrCtrl(usrServices usuarioService) {
        this.usuarioService = usuarioService;
    }

    // GET /usuarios
    @GetMapping
    public List<usuario> getusuarios(
            @RequestParam(required = false) String sortedBy,
            @RequestParam(required = false) String filter) {
        return usuarioService.findAllusuarios(sortedBy, filter);
    }

    // POST /usuarios
    @PostMapping
    public ResponseEntity<?> createusuario(@RequestBody usuario newusuario) {
        try {
            usuario createdusuario = usuarioService.createusuario(newusuario);
            return new ResponseEntity<>(createdusuario, HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    // PATCH /usuarios/{id}
    @PatchMapping("/{id}")
    public ResponseEntity<?> updateusuario(@PathVariable UUID id, @RequestBody usuario updatedusuario) {
        try {
            Optional<usuario> result = usuarioService.updateusuario(id, updatedusuario);
            if (result.isPresent()) {
                return ResponseEntity.ok(result.get());
            } else {
                return new ResponseEntity<>("usuario not found.", HttpStatus.NOT_FOUND);
            }
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    // DELETE /usuarios/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteusuario(@PathVariable UUID id) {
        if (usuarioService.deleteusuario(id)) {
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }
}
