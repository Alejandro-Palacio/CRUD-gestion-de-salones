package service;

import model.Usuario;

public class AuthService {
    private DatabaseService databaseService;
    private Usuario usuarioLogueado;

    public AuthService() {
        this.databaseService = DatabaseService.getInstance();
    }

    public boolean login(String username, String password) {
        Usuario usuario = databaseService.autenticarUsuario(username, password);
        if (usuario != null) {
            usuarioLogueado = usuario;
            return true;
        }
        return false;
    }

    public void logout() {
        usuarioLogueado = null;
    }

    public Usuario getUsuarioLogueado() {
        return usuarioLogueado;
    }

    public boolean isAdmin() {
        return usuarioLogueado != null && "ADMIN".equals(usuarioLogueado.getRol());
    }
}
