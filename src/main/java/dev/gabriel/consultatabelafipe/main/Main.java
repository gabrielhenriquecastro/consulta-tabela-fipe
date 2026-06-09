package dev.gabriel.consultatabelafipe.main;

import dev.gabriel.consultatabelafipe.model.Data;
import dev.gabriel.consultatabelafipe.model.Models;
import dev.gabriel.consultatabelafipe.model.Vehicle;
import dev.gabriel.consultatabelafipe.service.ConsumptionAPI;
import dev.gabriel.consultatabelafipe.service.ConvertData;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Scanner;
import java.util.stream.Collectors;

public class Main {

    private Scanner leitura = new Scanner(System.in);

    private ConsumptionAPI consumptionApi = new ConsumptionAPI();

    private ConvertData convert = new ConvertData();

    private final String BASE_URL = "https://parallelum.com.br/fipe/api/v1/";

    public void displayMenu(){
        System.out.println("Qual veículo deseja consultar? (Carros, motos ou caminhoes?");
        var desiredvehicle = leitura.nextLine();
        String address;

        if(desiredvehicle.toLowerCase().contains("carr")){
            address = BASE_URL + "carros/marcas";
        } else if(desiredvehicle.toLowerCase().contains("mot")){
            address = BASE_URL + "motos/marcas";
        } else {
            address = BASE_URL + "caminhoes/marcas";
        }

        var json = consumptionApi.obtainData(address);
        var marks = convert.obtainList(json, Data.class);
        marks.stream().sorted(Comparator.comparing(Data::codigo)).forEach(System.out::println);
        System.out.println("Informe o código da marca  desejada: ");
        var brandCode = leitura.nextLine();
        address += "/" + brandCode + "/modelos";
        json = consumptionApi.obtainData(address);
        var modelList = convert.obtainData(json, Models.class);

        System.out.println("\nModelos dessa marca: ");
        modelList.modelos().stream().
                sorted(Comparator.comparing(Data::codigo)).
                forEach(System.out::println);

        System.out.println("Digite um trecho do nome do carro a ser buscasdo: ");
        var nameVehicle = leitura.nextLine();

        List<Data> filteredModels   = modelList.modelos().stream()
                .filter(m -> m.nome().toLowerCase().contains(nameVehicle.toLowerCase()))
                .collect(Collectors.toList());

        System.out.println("\nModelos filtrados");
        filteredModels.forEach(System.out::println);

        System.out.println("Digite por favor o código do modelo para buscar os valores de avaliação:");
        var modelcode = leitura.nextLine();
        address += "/" + modelcode + "/anos";
        json = consumptionApi.obtainData(address);
        List<Data> years = convert.obtainList(json, Data.class);
        List<Vehicle> vehicles = new ArrayList<>();

        for (int i = 0; i < years.size(); i++) {
            var enderecoAnos = address + "/"+  years.get(i).codigo();
            json = consumptionApi.obtainData(enderecoAnos);
            Vehicle vehicle = convert.obtainData(json, Vehicle.class);
            vehicles.add(vehicle);
        }

        System.out.println("\n Todos os veículos filtrados com avaliação por ano: ");
        vehicles.forEach(System.out::println);

    }
}
