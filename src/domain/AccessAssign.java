package domain;

public class AccessAssign {
    static AccessLevel create(ALevelT level) {
        switch (level) {
            case LIMITED:
                return new LimitedAccess();
            case MANAGER:
                return new ManagerAccess();
            case ADMIN:
                return new AdminAccess();
            default:
                return null;
        }
    }
}
