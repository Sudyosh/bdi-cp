package th.or.bdi.fund.service.project.dto;

public class ExpenseCategoryDto {
    private ExpenseCategoryDto() {
        throw new IllegalStateException("Utility class");
    }

    public static class ExpenseCategoryResponse {
        Long id;
        String name;
        boolean isDeleted;
    }
}
