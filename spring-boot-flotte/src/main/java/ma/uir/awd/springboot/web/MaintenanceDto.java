package ma.uir.awd.springboot.web;

import ma.uir.awd.model.Maintenance;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MaintenanceDto(Long id, String type, LocalDate dateDebut, LocalDate dateFin,
                             BigDecimal cout, Integer kilometrage, String description) {

    public static MaintenanceDto de(Maintenance m) {
        return new MaintenanceDto(m.getId(), m.getType().name(), m.getDateDebut(), m.getDateFin(),
                m.getCout(), m.getKilometrage(), m.getDescription());
    }
}
