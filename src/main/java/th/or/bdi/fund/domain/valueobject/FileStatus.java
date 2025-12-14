package th.or.bdi.fund.domain.valueobject;

public enum FileStatus {
    PENDING,
    PROCESSING,
    SUCCESS,
    ERROR;

    public boolean isCompleted() {
        return this == SUCCESS || this == ERROR;
    }

    public boolean canTransitionTo(FileStatus newStatus) {
        if (this == PENDING) {
            return newStatus == PROCESSING || newStatus == ERROR;
        } else if (this == PROCESSING) {
            return newStatus == SUCCESS || newStatus == ERROR;
        }
        return false; // SUCCESS and ERROR are terminal states
    }
}
