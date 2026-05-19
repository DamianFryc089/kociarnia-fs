package damianfryc.dailycat.daily_cat_user.mappers;

import damianfryc.dailycat.daily_cat_user.dto.DailyCatUserInfo;
import damianfryc.dailycat.daily_cat_user.models.DailyCatUser;

public class DailyCatUserMapper {
    private DailyCatUserMapper() {
    }

    public static DailyCatUserInfo mapToValue(DailyCatUser dailyCatUser) {
        return new DailyCatUserInfo(
                dailyCatUser.getId(),
                dailyCatUser.getUser().getUsername()
        );
    }
}
