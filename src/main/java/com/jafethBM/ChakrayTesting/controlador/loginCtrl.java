package com.jafethBM.ChakrayTesting.controlador;

import com.jafethBM.ChakrayTesting.modelo.usuario;
import com.jafethBM.ChakrayTesting.services.usrServices;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

class LoginRequest {
    public String tax_id;
    public String password;

    public String getTax_id() {
        return tax_id;
    }

    public void setTax_id(String tax_id) {
        this.tax_id = tax_id;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}

@RestController
@RequestMapping("/login")
public class loginCtrl {

    private final usrServices usrServices;

    public loginCtrl(usrServices usrServices) {
        this.usrServices = usrServices;
    }

    // POST /login
    @PostMapping
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        Optional<usuario> userOptional = usrServices.authenticate(request.getTax_id(), request.getPassword());

        if (userOptional.isPresent()) {
            return ResponseEntity.ok(userOptional.get());
        }
        return new ResponseEntity<>("Invalid tax_id or password.", HttpStatus.UNAUTHORIZED); // 401
    }

}
