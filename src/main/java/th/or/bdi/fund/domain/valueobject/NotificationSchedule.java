package th.or.bdi.fund.domain.valueobject;

public class NotificationSchedule {
    public enum EntityType {
        PROJECT,
        CONTRACT
    }

    public enum NotifyType {
        PAYMENT_DUE,
        CONTRACT_END
    }

}
