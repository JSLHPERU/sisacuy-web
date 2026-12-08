package com.lerihuira.sisacuy.bean;

import com.lerihuira.sisacuy.dao.PozaDAO;
import com.lerihuira.sisacuy.dto.PozaEstadoDTO;
import javax.annotation.PostConstruct;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.ViewScoped;
import java.io.Serializable;
import java.util.List;

@ManagedBean(name = "pozaBean")
@ViewScoped
public class PozaBean implements Serializable {
    private List<PozaEstadoDTO> listaPozas;
    private Integer galponSeleccionado = 0;
    private String etapaSeleccionada = "TODAS";

    @PostConstruct
    public void init() {
        filtrarPozas();
    }

    public void filtrarPozas() {
        try {
            listaPozas = new PozaDAO().listarDashboardPozas(galponSeleccionado, etapaSeleccionada);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public List<PozaEstadoDTO> getListaPozas() {
        return listaPozas;
    }

    public Integer getGalponSeleccionado() {
        return galponSeleccionado;
    }

    public void setGalponSeleccionado(Integer galponSeleccionado) {
        this.galponSeleccionado = galponSeleccionado;
    }

    public String getEtapaSeleccionada() {
        return etapaSeleccionada;
    }

    public void setEtapaSeleccionada(String etapaSeleccionada) {
        this.etapaSeleccionada = etapaSeleccionada;
    }
}