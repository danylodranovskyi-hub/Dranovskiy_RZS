package com.example.sales;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Точка входу сервісу.
 * {@code @EnableScheduling} вмикає щомісячну автоматичну розсилку звітів.
 */
// Відповідає за: запуск Spring Boot застосунку та вмикання планувальника (@Scheduled).
@SpringBootApplication
@EnableScheduling
public class SalesApplication {

    public static void main(String[] args) {
        SpringApplication.run(SalesApplication.class, args);
    }
}
/**
 * заповнення данних - $sales = @(
 *'{"manager":"Іван Петренко","product":"Ноутбук Lenovo","amount":25000,"region":"Захід","date":"2026-08-10"}',
 *'{"manager":"Марія Шевченко","product":"Принтер HP","amount":6500,"region":"Центр","date":"2026-08-12"}',
 *'{"manager":"Олег Ковальчук","product":"Монітор Dell","amount":8000.5,"region":"Схід","date":"2026-08-14"}',
 *'{"manager":"Іван Петренко","product":"Клавіатура","amount":1200,"region":"Захід","date":"2026-08-15"}',
 *'{"manager":"Марія Шевченко","product":"Ноутбук ASUS","amount":32000,"region":"Північ","date":"2026-08-18"}',
 *'{"manager":"Олег Ковальчук","product":"Мишка Logitech","amount":900,"region":"Схід","date":"2026-08-20"}'
 * $i = 0
 * foreach ($s in $sales) {
 * $i++
 * $file = "$env:TEMP\sale$i.json"
 * [System.IO.File]::WriteAllText($file, $s, [System.Text.UTF8Encoding]::new($false))
 * curl.exe -s -o NUL -w "sale $i -> %{http_code}`n" -X POST http://localhost:8080/sales -H "Content-Type: application/json; charset=utf-8" --data-binary "@$file"
 * запуск розсилки пдф Invoke-WebRequest -Uri "http://localhost:8080/reports/send?month=2026-08" -Method Post
 */