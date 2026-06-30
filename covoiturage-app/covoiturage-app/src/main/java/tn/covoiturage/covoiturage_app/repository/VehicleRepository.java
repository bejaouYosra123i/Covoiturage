package tn.covoiturage.covoiturage_app.repository;

import tn.covoiturage.covoiturage_app.model.Vehicle;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VehicleRepository extends JpaRepository<Vehicle, Long> {
    List<Vehicle> findByConducteurId(Long conducteurId);
}