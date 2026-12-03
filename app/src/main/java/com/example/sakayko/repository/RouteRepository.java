package com.example.sakayko.repository;

import com.example.sakayko.model.Route;

import java.util.ArrayList;
import java.util.List;

public class RouteRepository {

    private static List<Route> routeList;

    public static List<Route> getAllRoutes() {
        if (routeList == null) {
            routeList = new ArrayList<>();

            // 1. Mintal - City Center
            routeList.add(new Route(
                    "ROUTE_001",
                    "Mintal - Davao City Center",
                    "MINTAL / DAVAO CITY",
                    "Mintal / UP Mindanao / USEP Mintal",
                    "City Hall / San Pedro / Claveria",
                    "Mintal Relocation Junction / Mintal Public Market",
                    "San Pedro St. near Davao City Hall / Claveria St.",
                    "1. Board a jeepney with 'MINTAL / DAVAO CITY' signboard at Mintal Junction.\n" +
                    "2. Travel via Ulas Highway, Matina Crossing, and Bankerohan Bridge.\n" +
                    "3. Alight at Claveria or San Pedro St. near Davao City Hall.",
                    false,
                    ""
            ));

            // 2. Toril - City Center
            routeList.add(new Route(
                    "ROUTE_002",
                    "Toril - Roxas / Ateneo de Davao",
                    "TORIL / ROXAS / ATENEO",
                    "Toril Public Market / Gaisano Grand Toril",
                    "Roxas Avenue / Ateneo de Davao University",
                    "Toril Public Market Terminal",
                    "Ateneo de Davao (Roxas Avenue Campus)",
                    "1. Wait at Toril Terminal for a jeepney marked 'TORIL / ROXAS'.\n" +
                    "2. Ride through McArthur Highway via Bangkal, Matina, and Bankerohan.\n" +
                    "3. Get off right in front of Ateneo de Davao University along Roxas Avenue.",
                    false,
                    ""
            ));

            // 3. Calinan - City Center
            routeList.add(new Route(
                    "ROUTE_003",
                    "Calinan - Bankerohan / City Center",
                    "CALINAN / DAVAO CITY",
                    "Calinan Public Market",
                    "Bankerohan Public Market / Pichon St.",
                    "Calinan Terminal / Lacson Junction",
                    "Pichon St. (near Bankerohan Bridge)",
                    "1. Board any jeepney marked 'CALINAN / DAVAO CITY'.\n" +
                    "2. Pass through Tugbok, Mintal, Ulas, and Bangkal.\n" +
                    "3. Alight at Bankerohan Market or Pichon Street.",
                    false,
                    ""
            ));

            // 4. Matina - UIC Main / Bonifacio
            routeList.add(new Route(
                    "ROUTE_004",
                    "Matina - UIC Bonifacio / City Center",
                    "MATINA / CLAVERIA / BONIFACIO",
                    "Matina Crossing / SM City Davao",
                    "UIC Bonifacio Campus / People's Park",
                    "Matina Crossing Pedestrian Overpass",
                    "Bonifacio Street near UIC Main Campus",
                    "1. Board 'MATINA / CLAVERIA' or 'MATINA / BONIFACIO' jeepney.\n" +
                    "2. Route passes SM City Davao, Matina Enclaves, and Bankerohan Bridge.\n" +
                    "3. Get off at Bonifacio Street for UIC Main Campus or People's Park.",
                    false,
                    ""
            ));

            // 5. Buhangin - Agdao - City Center
            routeList.add(new Route(
                    "ROUTE_005",
                    "Buhangin - Agdao - Magsaysay",
                    "BUHANGIN / AGDAO / MAGSAYSAY",
                    "Buhangin Gym / Ladislawa",
                    "Agdao Public Market / Magsaysay Park",
                    "Buhangin Main Road / Milan Junction",
                    "Magsaysay Park / Sta. Ana Church",
                    "1. Look for 'BUHANGIN / AGDAO' signboard along Buhangin Road.\n" +
                    "2. Travel through Dacudao Avenue and Agdao Market.\n" +
                    "3. Alight near Magsaysay Park or Sta. Ana Avenue.",
                    false,
                    ""
            ));

            // 6. Sasa / R. Castillo - Claveria
            routeList.add(new Route(
                    "ROUTE_006",
                    "Sasa - R. Castillo - Claveria",
                    "SASA / R. CASTILLO / CLAVERIA",
                    "Sasa Ferry Terminal",
                    "Claveria St. / San Pedro St.",
                    "Sasa Ferry Port Entrance",
                    "Claveria St. Junction",
                    "1. Take jeepney with signboard 'SASA via R. CASTILLO'.\n" +
                    "2. Passes Lapu-Lapu St., Agdao, and Magsaysay Avenue.\n" +
                    "3. Get off along Claveria Street.",
                    false,
                    ""
            ));

            // 7. Panacan to SM City Davao (TRANSFER REQUIRED)
            routeList.add(new Route(
                    "ROUTE_007",
                    "Panacan to SM City Davao (via Transfer)",
                    "PANACAN -> MATINA / SM CITY",
                    "Panacan Relocation / Km. 13",
                    "SM City Davao (Ecoland)",
                    "Panacan Km. 13 Bus Stop",
                    "SM City Davao Main Entrance",
                    "1. Board 'PANACAN / DAVAO CITY' jeepney to Claveria St.\n" +
                    "2. Get off at Claveria Street / Aldevinco.\n" +
                    "3. Transfer to a 'MATINA / SM CITY' or 'Uyanguren to Matina' jeepney.\n" +
                    "4. Ride until SM City Davao Ecoland.",
                    true,
                    "TRANSFER REQUIRED AT CLAVERIA ST.:\n• Alight at Claveria Street / Aldevinco Shopping Center.\n• Wait at the jeepney stop and look for signboard: 'MATINA / SM CITY'.\n• Fare: 2 rides required."
            ));

            // 8. Buhangin to Ecoland Bus Terminal (TRANSFER REQUIRED)
            routeList.add(new Route(
                    "ROUTE_008",
                    "Buhangin to Ecoland Overland Transport Terminal (via Transfer)",
                    "BUHANGIN -> ECOLAND TERMINAL",
                    "Buhangin Milan Junction",
                    "Ecoland Bus Terminal (DCOTT)",
                    "Buhangin Milan Junction Shell Station",
                    "Ecoland Bus Terminal Entrance",
                    "1. Take 'BUHANGIN / CLAVERIA' jeepney to Magallanes St.\n" +
                    "2. Get off near Magallanes St. / San Pedro Cathedral.\n" +
                    "3. Transfer to 'TORIL', 'MATINA', or 'ECOLAND' bound jeepney.\n" +
                    "4. Alight at Ecoland Bus Terminal (DCOTT).",
                    true,
                    "TRANSFER REQUIRED AT MAGALLANES ST.:\n• Get off near San Pedro Cathedral / Magallanes St.\n• Cross safely to the southbound jeepney bay.\n• Board any 'MATINA / ECOLAND' jeepney."
            ));

            // 9. Roxas Avenue to Bunawan
            routeList.add(new Route(
                    "ROUTE_009",
                    "Roxas Avenue - Bunawan / Tibungco",
                    "ROXAS / BUNAWAN / TIBUNGCO",
                    "Roxas Avenue / Ateneo de Davao",
                    "Bunawan Public Market / Lasang",
                    "Roxas Avenue (in front of Ateneo de Davao)",
                    "Bunawan Public Market Junction",
                    "1. Wait along Roxas Avenue for a jeepney with signboard 'ROXAS / BUNAWAN'.\n" +
                    "2. Route passes J.P. Laurel Avenue, Bajada, Lanang, Panacan, and Tibungco.\n" +
                    "3. Alight at Bunawan Public Market Junction.",
                    false,
                    ""
            ));

            // 10. Ecoland Bus Terminal to Panabo City (TRANSFER REQUIRED)
            routeList.add(new Route(
                    "ROUTE_010",
                    "Ecoland Terminal to Panabo City (via Transfer)",
                    "ECOLAND -> PANACAN / PANABO",
                    "Ecoland Bus Terminal (DCOTT)",
                    "Panabo City Bus / Jeepney Terminal",
                    "Ecoland Overland Transport Terminal Entrance",
                    "Panabo City Terminal / Gaisano Grand Panabo",
                    "1. Board 'PANACAN / ECOLAND' or 'Uyanguren to Panacan' jeepney from Ecoland Terminal.\n" +
                    "2. Ride through Bankerohan, Bajada, Lanang, and alight at Panacan Relocation Bus Stop.\n" +
                    "3. Transfer to a northbound bus or regional jeepney signed 'PANABO / TAGUM'.\n" +
                    "4. Alight at Panabo City Terminal.",
                    true,
                    "TRANSFER REQUIRED AT PANACAN JUNCTION:\n• Alight at Panacan Relocation Bus Stop.\n• Board any northbound provincial bus or regional jeepney marked 'PANABO' or 'TAGUM'.\n• Fare: 2 rides required."
            ));
        }
        return routeList;
    }

    public static List<Route> searchRoutes(String query) {
        List<Route> results = new ArrayList<>();
        if (query == null || query.trim().isEmpty()) {
            return getAllRoutes();
        }
        String lowerQuery = query.toLowerCase().trim();
        for (Route route : getAllRoutes()) {
            if (route.getRouteName().toLowerCase().contains(lowerQuery) ||
                route.getOrigin().toLowerCase().contains(lowerQuery) ||
                route.getDestination().toLowerCase().contains(lowerQuery) ||
                route.getSignboard().toLowerCase().contains(lowerQuery) ||
                route.getBoardingPoint().toLowerCase().contains(lowerQuery) ||
                route.getDropOffPoint().toLowerCase().contains(lowerQuery)) {
                results.add(route);
            }
        }
        return results;
    }
}
