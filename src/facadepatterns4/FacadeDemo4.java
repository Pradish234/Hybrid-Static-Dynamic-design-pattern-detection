package facadepatterns4;

class FlightService {
    public void bookFlight(String from, String to) {
        System.out.println("FlightService: booking flight " + from + " -> " + to);
    }
}

class HotelService {
    public void bookHotel(String city) {
        System.out.println("HotelService: booking hotel in " + city);
    }
}

class TaxiService {
    public void bookTaxi(String city) {
        System.out.println("TaxiService: booking taxi in " + city);
    }
}

class TravelFacade {
    private final FlightService flightService;
    private final HotelService hotelService;
    private final TaxiService taxiService;

    public TravelFacade(FlightService flightService,
                        HotelService hotelService,
                        TaxiService taxiService) {
        this.flightService = flightService;
        this.hotelService = hotelService;
        this.taxiService = taxiService;
    }

    public void bookTrip(String from, String to) {
        System.out.println("=== Booking full trip ===");
        flightService.bookFlight(from, to);
        hotelService.bookHotel(to);
        taxiService.bookTaxi(to);
    }
}

public class FacadeDemo4 {
    public static void main(String[] args) {
        FlightService fs = new FlightService();
        HotelService hs = new HotelService();
        TaxiService ts = new TaxiService();

        TravelFacade facade = new TravelFacade(fs, hs, ts);
        facade.bookTrip("Kochi", "Bangalore");
    }
}
