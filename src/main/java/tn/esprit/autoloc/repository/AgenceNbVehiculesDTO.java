package tn.esprit.autoloc.repository;

public class AgenceNbVehiculesDTO {
    private String nomAgence;
    private Long nbVehicules;

    public AgenceNbVehiculesDTO(String nomAgence, Long nbVehicules) {
        this.nomAgence = nomAgence;
        this.nbVehicules = nbVehicules;
    }


    public String getNomAgence() { return nomAgence; }
    public Long getNbVehicules() { return nbVehicules; }

}