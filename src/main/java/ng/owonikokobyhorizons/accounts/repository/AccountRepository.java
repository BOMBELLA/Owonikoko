package ng.owonikokobyhorizons.accounts.repository;

import ng.owonikokobyhorizons.accounts.model.Account;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountRepository extends JpaRepository<Account, String> {
}
