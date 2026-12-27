package de.gichinsan.arbeitszeiterfassung.controller;

import de.gichinsan.arbeitszeiterfassung.model.Employee;
import de.gichinsan.arbeitszeiterfassung.service.EmployeeService;
import de.gichinsan.arbeitszeiterfassung.service.WorkHoursService;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class ReportControllerTest {

    @ParameterizedTest
    @CsvSource({
            "2021-03-31, 1, 2021-02",
            "2024-03-31, 1, 2024-02",
            "2021-05-31, 1, 2021-04",
            "2021-02-28, 2, 2020-12",
            "2021-01-31, 2, 2020-11",
            "2021-03-31, 0, 2021-03"
    })
    void usesSameMonthForAllReportFields(LocalDate today, int offset, YearMonth expected) {
        ReportController report = spy(new ReportController());
        doReturn(today).when(report).today();
        WorkHoursService hours = mock(WorkHoursService.class);
        report.setService(hours);
        EmployeeService employees = mock(EmployeeService.class);
        report.setEmployeeService(employees);
        Employee employee = new Employee();
        employee.setWeeklyWorkinghours(40);
        when(employees.getAllEmployee()).thenReturn(List.of(employee));
        int month = expected.getMonthValue();
        int year = expected.getYear();
        doReturn("20").when(report).getWorkDaysOfMonth(anyInt(), anyInt());

        String value = Integer.toString(offset);
        assertThat(report.getMonthByName(value)).isEqualTo(expected.getMonth().name());
        report.getWorkinghoursByMonthValue(value);
        verify(hours).findByMonthOrderByDate(month, year);
        report.getSumByMonth(offset);
        verify(hours).findByMonthSumByWorkingHours(month, year);
        assertThat(report.getSollWorkinghours(offset)).isEqualTo("160:00");
        verify(report).getWorkDaysOfMonth(year, month);
    }
}
