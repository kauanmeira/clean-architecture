package com.kauan.paiva.clean_arch.domain.entities;

import com.kauan.paiva.clean_arch.domain.entities.usuario.Usuario;
import com.kauan.paiva.clean_arch.domain.entities.usuario.FabricaUsuario;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class UsuarioTest {

    @Test
    public void naoDeveCadastrarUsuarioComCpfNoFormatoInvalido() {
        assertThrows(IllegalArgumentException.class, () -> new Usuario("12345678912", "Kauan", LocalDate.of(2000, 1, 1), "kauan@kauan.com"));
    }

    @Test
    public void deveCriarUsuarioUsandoFabricaDeUsuario(){
        FabricaUsuario fabricaUsuario = new FabricaUsuario();
        Usuario usuario = fabricaUsuario.fabricarUsuarioComNomeCpfNascimento( "461.495.928-80","Kauan", LocalDate.of(2002, 4, 19));

        assertEquals("Kauan", usuario.getNome());
        assertEquals("461.495.928-80", usuario.getCpf());
        assertEquals(LocalDate.of(2002, 4, 19), usuario.getNascimento());
    }

    @Test
    public void deveIncluirEnderecoNoUsuario(){
        FabricaUsuario fabricaUsuario = new FabricaUsuario();
        Usuario usuario = fabricaUsuario.fabricarUsuarioComNomeCpfNascimento( "461.495.928-80","Kauan", LocalDate.of(2002, 4, 19));
        usuario = fabricaUsuario.incluirEndereco("12345678", 123, "Casa");

        assertEquals("12345678", usuario.getEndereco().getCep());
        assertEquals(123, usuario.getEndereco().getNumero());
        assertEquals("Casa", usuario.getEndereco().getComplemento());
    }
}
