package segundum.beans;

import javax.enterprise.context.RequestScoped;
import javax.inject.Named;
import javax.faces.context.FacesContext;
import org.primefaces.PrimeFaces;

@Named("sessionBean")
@RequestScoped
public class SessionBean {

    public boolean isLogueado() {
        return FacesContext.getCurrentInstance().getExternalContext().getSessionMap().get("usuario") != null;
    }
    
    /**
     * Muestra popup informativo de que se requiere login
     */
    public void mostrarPopupLogin() {
        PrimeFaces.current().executeScript("PF('dlgRequiereLogin').show();");
    }
}
