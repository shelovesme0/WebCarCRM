package ua.kpi.webcarcrm.user.dto;

/** Regular expressions shared by user DTOs. */
final class ValidationPatterns {

    /** At least one letter (Latin or Cyrillic) and at least one digit. */
    static final String PASSWORD = "^(?=.*[A-Za-zА-Яа-яЁёІіЇїЄєҐґ])(?=.*\\d).+$";

    /** Optional phone: digits, spaces, brackets, dashes, optional leading plus; 7-20 characters. */
    static final String PHONE = "^$|^\\+?[0-9 ()\\-]{7,20}$";

    private ValidationPatterns() {
    }
}
