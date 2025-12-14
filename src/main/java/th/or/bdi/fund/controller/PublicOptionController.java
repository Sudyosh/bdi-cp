package th.or.bdi.fund.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import th.or.bdi.fund.domain.valueobject.Option;
import th.or.bdi.fund.domain.valueobject.TechSector;
import th.or.bdi.fund.service.options.OptionService;

@RestController
@RequestMapping("/api/v1/public/options")
@Tag(name = "Public Options", description = "ตัวเลือก")
@RequiredArgsConstructor
public class PublicOptionController {
    private final OptionService optionService;

    @GetMapping("/tech-sectors")
    @Operation(summary = "รายการหมวดธุรกิจทั้งหมด")
    public List<Option<TechSector>> listTechSectors() {
        return optionService.listTechSectors();
    }

    @GetMapping("/business-types")
    @Operation(summary = "รายการประเภทธุรกิจทั้งหมด")
    public List<Option<Integer>> listBusinessTypes() {
        return optionService.listBusinessTypes();
    }

    @GetMapping("/industry-types")
    @Operation(summary = "รายการประเภทอุตสาหกรรมทั้งหมด")
    public List<Option<Integer>> listIndustryTypes() {
        return optionService.listIndustryTypes();
    }

    @GetMapping("/provinces")
    @Operation(summary = "รายการจังหวัด")
    public List<Option<Integer>> listProvinces() {
        return optionService.listProvinces();
    }

    @GetMapping("/project-types")
    @Operation(summary = "รายการประเภทโครงการทั้งหมด")
    public List<Option<Integer>> getAllProjectTypes() {
        return optionService.listTypes();
    }
}
