package com.lerihuira.sisacuy.bean;

import com.lerihuira.sisacuy.dao.UsuarioDAO;
import com.lerihuira.sisacuy.dto.UsuarioDTO;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.SessionScoped;
import javax.faces.context.FacesContext;
import java.io.Serializable;

@ManagedBean(name = "loginBean")
@SessionScoped
public class LoginBean implements Serializable {
    private String username;
    private String password;
    private UsuarioDTO usuarioLogueado;

    public String ingresar() {
        try {
            usuarioLogueado = new UsuarioDAO().autenticar(username, password);
            if (usuarioLogueado != null) {
                FacesContext.getCurrentInstance().getExternalContext().getSessionMap().put("usuarioActivo",
                        usuarioLogueado);
                return "dashboard";
            }
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Acceso Denegado:",
                            "Usuario o contraseña incorrectos."));
        } catch (Exception e) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_FATAL, "Error de conexión:", e.getMessage()));
        }
        return null;
    }

    public String cerrarSesion() {
        FacesContext.getCurrentInstance().getExternalContext().invalidateSession();
        return "login?faces-redirect=true";
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public UsuarioDTO getUsuarioLogueado() {
        return usuarioLogueado;
    }
}