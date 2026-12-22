package de.htw_berlin.mininotion;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DeadlineRepository extends JpaRepository<Deadline, Long> {
    List<Deadline> findAllByOrderByDueDateAsc();
}
