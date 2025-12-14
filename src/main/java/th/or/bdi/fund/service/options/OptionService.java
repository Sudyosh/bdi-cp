package th.or.bdi.fund.service.options;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import th.or.bdi.fund.domain.valueobject.Option;
import th.or.bdi.fund.domain.valueobject.TechSector;
import th.or.bdi.fund.repository.BDIAccBusinessTypeRepository;
import th.or.bdi.fund.repository.BDIAccIndustryTypeRepository;
import th.or.bdi.fund.repository.ProjectTypeRepository;
import th.or.bdi.fund.repository.ThaiProvinceRepository;

@Service
@RequiredArgsConstructor
public class OptionService {

    private final BDIAccBusinessTypeRepository bdiAccBusinessTypeRepository;
    private final BDIAccIndustryTypeRepository bdiAccIndustryTypeRepository;
    private final ThaiProvinceRepository thaiProvinceRepository;
    private final ProjectTypeRepository ProjectTypeRepository;

    public List<Option<TechSector>> listTechSectors() {
        return Arrays.stream(TechSector.values())
                .map(t -> new Option<>(t.getDescription(), t))
                .collect(Collectors.toList());
    }

    public List<Option<Integer>> listBusinessTypes() {
        return bdiAccBusinessTypeRepository.findAll().stream()
                .map(b -> new Option<>(b.getType(), b.getId()))
                .collect(Collectors.toList());
    }

    public List<Option<Integer>> listIndustryTypes() {
        return bdiAccIndustryTypeRepository.findAll().stream()
                .map(i -> new Option<>(i.getType(), i.getId()))
                .collect(Collectors.toList());
    }

    public List<Option<Integer>> listProvinces() {
        return thaiProvinceRepository.findAll().stream().map(p -> new Option<>(p.getNameTH(), p.getId())).toList();
    }

    public List<Option<Integer>> listTypes() {
        return ProjectTypeRepository.findAll().stream()
                .map(t -> new Option<>(t.getTypeName(), t.getId(), t.getNumber()))
                .collect(Collectors.toList());
    }
}
