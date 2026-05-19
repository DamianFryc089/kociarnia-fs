package damianfryc.dailycat.daily_cat_user.repositories;

import damianfryc.dailycat.daily_cat_user.models.DailyCatUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DailyCatUserRepository extends JpaRepository<DailyCatUser, Long> {

}
