package com.mx.cbtis.gestor.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.mx.cbtis.gestor.modelo.Usuario;
import com.mx.cbtis.gestor.repository.UsuarioRepository;

@RestController
public class UsuarioController {
	
	@Autowired
	UsuarioRepository usuariotable;

	private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

	@PostMapping("/getUsuarioLogin")
	public Usuario getUsuarioLogin(@RequestBody Usuario userParam) {
		Usuario user = new Usuario();
		if (userParam == null || userParam.getCorreo_electronico() == null || userParam.getContrasena() == null) {
			user.setNombre("000");
			return user;
		}

		Optional<Usuario> optionaluser = usuariotable.findByCorreo(userParam.getCorreo_electronico());

		if (optionaluser.isPresent()
				&& optionaluser.get().getContrasena() != null
				&& passwordEncoder.matches(userParam.getContrasena(), optionaluser.get().getContrasena())) {
			user = optionaluser.get();
		} else {
			user.setNombre("000");
		}

		return user;
	}
	
	@GetMapping("/buscarUsuario")
	public Usuario getUsuario(@RequestParam int id) {
		
		Usuario buscar = new Usuario();
		Optional<Usuario> usuario = usuariotable.findById(id);
		if(usuario.isPresent())
		{
			buscar = usuario.get();
		}
		
		return buscar;
	}
	
	@PostMapping("/addUsuario")
	public int addUsuario(@RequestBody Usuario usuario) {
		int flag = 0;
		if(usuario != null) {
			hashPasswordIfNeeded(usuario);
			usuariotable.save(usuario);
			flag = 1;
		}
		
		return flag;
	}
	
	@PostMapping("/updateUsuario")
	public int updateUsuario(@RequestBody Usuario usuario) {
		int flag = 0;
		if(usuario != null) {
			hashPasswordIfNeeded(usuario);
			usuariotable.save(usuario);
			flag = 1;
		}
		
		return flag;
	}

	private void hashPasswordIfNeeded(Usuario usuario) {
		String raw = usuario.getContrasena();
		if (raw != null && !raw.isEmpty() && !isBcryptHash(raw)) {
			usuario.setContrasena(passwordEncoder.encode(raw));
		}
	}

	private boolean isBcryptHash(String value) {
		return value.startsWith("$2a$") || value.startsWith("$2b$") || value.startsWith("$2y$");
	}
	
	@DeleteMapping("/deleteUsuario")
	public int deleteUsuario(@RequestBody Usuario usuario) {
		int flag = 0;
		if(!usuario.equals(null)) {
			usuariotable.delete(usuario);
			flag = 1;
		}
		
		return flag;
	}
	
	@PostMapping("/buscarUsuarios")
	public List<Usuario> getUsuarios(){
		List<Usuario> listaUsuarios = new ArrayList<>(); 
		usuariotable.findAll().forEach(listaUsuarios::add);
		return listaUsuarios;
	}		
}
