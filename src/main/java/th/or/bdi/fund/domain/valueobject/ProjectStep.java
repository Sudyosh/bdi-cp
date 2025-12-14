package th.or.bdi.fund.domain.valueobject;

public class ProjectStep {
    public enum Step {
        NONE("-"),
        REGISTRATION_OPEN("รับสมัคร"),
        PENDING_REVIEW("รอพิจารณา"),
        PROJECT_CLOSED("ปิดโครงการ");

        private final String description;

        Step(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

}
