package fr.umontpellier.hai704i.hotel;

import fr.umontpellier.hai704i.hotel.adaptateur.PointAccesHotelImpl;
import jakarta.xml.ws.Endpoint;

public class LancerHotel {

    public static void main(String[] args) {
        int port = (args.length > 0) ? Integer.parseInt(args[0]) : 8091;
        String url = "http://localhost:" + port + "/hotel";
        Endpoint.publish(url, new PointAccesHotelImpl());
        System.out.println("Service hotel publie : " + url);
        System.out.println("Contrat WSDL         : " + url + "?wsdl");
    }
}
