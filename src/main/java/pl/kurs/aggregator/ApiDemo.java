package pl.kurs.aggregator;

public class ApiDemo {
    public static void main(String[] args) {
        UserDto user = ApiClient.get("https://jsonplaceholder.typicode.com/users/5", UserDto.class);

        UserReport report = UserReportService.getUserReportAsync(5L);

        System.out.println("UŻYTKOWNIK: " + report.user());
        System.out.println("DO ZROBIENIA: " + report.pendingTodos());
        System.out.println("OSTATNIE POSTY: " + report.latestPosts());
        System.out.println("POGODA: " + report.weather());

        UserReportService.saveReport(report);
        System.out.println("ZAPISANO RAPORT DO PLIKU");
    }
}
