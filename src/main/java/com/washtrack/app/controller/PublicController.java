package com.washtrack.app.controller;

import com.washtrack.app.common.ApiResponse;
import com.washtrack.app.common.enums.Status;
import com.washtrack.app.dto.CompanyDto;
import com.washtrack.app.dto.PlanDto;
import com.washtrack.app.dto.SocietyDto;
import com.washtrack.app.dto.WingDto;
import com.washtrack.app.model.Company;
import com.washtrack.app.model.Society;
import com.washtrack.app.model.Wing;
import com.washtrack.app.repository.CompanyRepository;
import com.washtrack.app.repository.SocietyRepository;
import com.washtrack.app.repository.WingRepository;
import com.washtrack.app.service.PlanService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/public")
@RequiredArgsConstructor
public class PublicController {

    private final CompanyRepository companyRepository;
    private final SocietyRepository societyRepository;
    private final WingRepository wingRepository;
    private final PlanService planService;

    @GetMapping("/companies")
    public ApiResponse<List<CompanyDto>> listCompanies() {
        List<Company> companies = companyRepository.findAllByStatus(Status.ACTIVE);
        return ApiResponse.ok(companies.stream()
                .map(CompanyDto::from)
                .toList());
    }

    @GetMapping("/companies/{id}/societies")
    public ApiResponse<List<SocietyDto>> listSocietiesForCompany(@PathVariable Long id) {
        List<Society> societies = societyRepository.findAllByCompanyIdAndStatus(id, Status.ACTIVE);
        return ApiResponse.ok(societies.stream()
                .map(SocietyDto::from)
                .toList());
    }

    @GetMapping("/societies/{id}/wings")
    public ApiResponse<List<WingDto>> listWingsForSociety(@PathVariable Long id) {
        List<Wing> wings = wingRepository.findAllBySocietyIdAndStatus(id, Status.ACTIVE);
        return ApiResponse.ok(wings.stream()
                .map(WingDto::from)
                .toList());
    }

    @GetMapping("/plans/{societyId}")
    public ApiResponse<List<PlanDto>> listPlansForSociety(@PathVariable Long societyId) {
        return ApiResponse.ok(planService.getAvailablePlans(societyId));
    }
}
