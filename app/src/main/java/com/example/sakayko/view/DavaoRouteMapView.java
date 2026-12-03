package com.example.sakayko.view;

import org.osmdroid.tileprovider.tilesource.XYTileSource;
import org.osmdroid.util.MapTileIndex;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.drawable.GradientDrawable;
import android.util.AttributeSet;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.sakayko.model.Route;

import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.BoundingBox;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.views.overlay.Overlay;
import org.osmdroid.views.overlay.Polyline;

import java.util.ArrayList;
import java.util.List;

public class DavaoRouteMapView extends MapView {

    public interface OnRouteNodeSelectedListener {
        void onRouteSelected(Route route);
    }

    private final List<RouteNode> nodes = new ArrayList<>();
    private final List<RouteConnection> activePath = new ArrayList<>();
    private final List<Overlay> routeOverlays = new ArrayList<>();

    private List<Route> currentRoutes = new ArrayList<>();

    private Route selectedRoute;
    private RouteNode startNode;
    private RouteNode endNode;
    private RouteNode transferNode;

    private OnRouteNodeSelectedListener listener;

    private boolean transferLegStarted = false;

    private static final int ROUTE_COLOR = Color.rgb(0, 121, 107);
    private static final int TRANSFER_COLOR = Color.rgb(238, 137, 37);

    private static final double DAVAO_LAT = 7.0731;
    private static final double DAVAO_LON = 125.6128;
    private static final String STADIA_API_KEY =
            "64ec9378-8771-4ccc-95ff-a0da189a79cc";

    public DavaoRouteMapView(Context context) {
        super(context);
        initializeMap(context);
    }

    public DavaoRouteMapView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        initializeMap(context);
    }

    public DavaoRouteMapView(
            Context context,
            @Nullable AttributeSet attrs,
            int defStyleAttr) {
        super(context, attrs);
        initializeMap(context);
    }

    private void initializeMap(Context context) {

        Configuration.getInstance()
                .setUserAgentValue("SakayKo/1.0 (com.example.sakayko)");

        java.io.File osmdroidFolder =
                new java.io.File(context.getFilesDir(), "osmdroid");

        java.io.File tileCache =
                new java.io.File(osmdroidFolder, "tiles");

        osmdroidFolder.mkdirs();
        tileCache.mkdirs();

        Configuration.getInstance()
                .setOsmdroidBasePath(osmdroidFolder);

        Configuration.getInstance()
                .setOsmdroidTileCache(tileCache);

        setTileSource(new XYTileSource(
                "StadiaAlidadeSmooth",
                0,
                20,
                256,
                ".png",
                new String[]{
                        "https://tiles.stadiamaps.com/tiles/alidade_smooth/"
                }
        ) {
            @Override
            public String getTileURLString(long tileIndex) {

                return getBaseUrl()
                        + MapTileIndex.getZoom(tileIndex)
                        + "/"
                        + MapTileIndex.getX(tileIndex)
                        + "/"
                        + MapTileIndex.getY(tileIndex)
                        + ".png?api_key="
                        + STADIA_API_KEY;
            }
        });

        setMultiTouchControls(true);
        setBuiltInZoomControls(false);
        setTilesScaledToDpi(true);

        getController().setZoom(12.5);

        getController().setCenter(
                new GeoPoint(DAVAO_LAT, DAVAO_LON)
        );

        setupNodes();

        getOverlays().add(new AttributionOverlay());
    }
    public void setOnRouteNodeSelectedListener(
            OnRouteNodeSelectedListener listener) {
        this.listener = listener;
    }

    public void setRoutes(List<Route> routes) {

        currentRoutes = routes == null
                ? new ArrayList<>()
                : new ArrayList<>(routes);
    }

    public void setSelectedRoute(Route route) {

        selectedRoute = route;

        buildSelectedPath(route);
        drawSelectedRoute();

        if (route != null) {
            post(this::fitSelectedRoute);
        }
    }

    private void setupNodes() {

        nodes.clear();

        // Approximate landmark coordinates in Davao City.
        // These are NOT verified jeepney road-route coordinates.

        addNode("Calinan Terminal", 7.1906, 125.4550);
        addNode("Mintal Junction", 7.0990, 125.4930);
        addNode("Toril Terminal", 7.0190, 125.5000);

        addNode("Bangkal / Ulas Jct", 7.0550, 125.5750);
        addNode("Matina Crossing / SM", 7.0640, 125.6060);
        addNode("Ecoland Bus Terminal", 7.0500, 125.5940);

        addNode("Bankerohan Market", 7.0645, 125.6000);
        addNode("Davao City Hall / San Pedro", 7.0648, 125.6080);

        addNode("Claveria Transfer Stop", 7.0700, 125.6100);
        addNode("Magallanes Transfer Stop", 7.0630, 125.6100);

        addNode("Roxas / Ateneo de Davao", 7.0730, 125.6120);
        addNode("UIC Bonifacio", 7.0670, 125.6120);

        addNode("Buhangin Milan Jct", 7.1020, 125.6150);
        addNode("Agdao Public Market", 7.0850, 125.6200);

        addNode("Sasa Ferry Port", 7.1210, 125.6540);
        addNode("Panacan Relocation", 7.1450, 125.6480);
        addNode("Bunawan / Tibungco", 7.1780, 125.6350);
    }

    private void addNode(String name, double latitude, double longitude) {

        nodes.add(
                new RouteNode(
                        name,
                        new GeoPoint(latitude, longitude)
                )
        );
    }

    private RouteNode node(String name) {

        for (RouteNode n : nodes) {

            if (n.name.equalsIgnoreCase(name)) {
                return n;
            }
        }

        return null;
    }

    private void addPath(RouteNode from, RouteNode to) {

        if (from == null || to == null) {
            return;
        }

        boolean isTransfer = transferLegStarted;

        activePath.add(
                new RouteConnection(from, to, isTransfer)
        );

        if (to == transferNode) {
            transferLegStarted = true;
        }
    }

    private void buildSelectedPath(Route route) {

        activePath.clear();

        startNode = null;
        endNode = null;
        transferNode = null;

        transferLegStarted = false;

        if (route == null) {
            return;
        }

        switch (route.getId()) {

            case "ROUTE_001":

                startNode = node("Mintal Junction");
                endNode = node("Davao City Hall / San Pedro");

                addPath(node("Mintal Junction"), node("Bangkal / Ulas Jct"));
                addPath(node("Bangkal / Ulas Jct"), node("Matina Crossing / SM"));
                addPath(node("Matina Crossing / SM"), node("Bankerohan Market"));
                addPath(node("Bankerohan Market"), node("Davao City Hall / San Pedro"));

                break;

            case "ROUTE_002":

                startNode = node("Toril Terminal");
                endNode = node("Roxas / Ateneo de Davao");

                addPath(node("Toril Terminal"), node("Bangkal / Ulas Jct"));
                addPath(node("Bangkal / Ulas Jct"), node("Matina Crossing / SM"));
                addPath(node("Matina Crossing / SM"), node("Bankerohan Market"));
                addPath(node("Bankerohan Market"), node("Davao City Hall / San Pedro"));
                addPath(node("Davao City Hall / San Pedro"), node("Roxas / Ateneo de Davao"));

                break;

            case "ROUTE_003":

                startNode = node("Calinan Terminal");
                endNode = node("Bankerohan Market");

                addPath(node("Calinan Terminal"), node("Mintal Junction"));
                addPath(node("Mintal Junction"), node("Bangkal / Ulas Jct"));
                addPath(node("Bangkal / Ulas Jct"), node("Matina Crossing / SM"));
                addPath(node("Matina Crossing / SM"), node("Bankerohan Market"));

                break;

            case "ROUTE_004":

                startNode = node("Matina Crossing / SM");
                endNode = node("UIC Bonifacio");

                addPath(node("Matina Crossing / SM"), node("Ecoland Bus Terminal"));
                addPath(node("Ecoland Bus Terminal"), node("Bankerohan Market"));
                addPath(node("Bankerohan Market"), node("UIC Bonifacio"));

                break;

            case "ROUTE_005":

                startNode = node("Buhangin Milan Jct");
                endNode = node("Agdao Public Market");

                addPath(node("Buhangin Milan Jct"), node("Agdao Public Market"));
                addPath(node("Agdao Public Market"), node("Davao City Hall / San Pedro"));

                break;

            case "ROUTE_006":

                startNode = node("Sasa Ferry Port");
                endNode = node("Davao City Hall / San Pedro");

                addPath(node("Sasa Ferry Port"), node("Agdao Public Market"));
                addPath(node("Agdao Public Market"), node("Davao City Hall / San Pedro"));

                break;

            case "ROUTE_007":

                startNode = node("Panacan Relocation");
                transferNode = node("Claveria Transfer Stop");
                endNode = node("Matina Crossing / SM");

                addPath(node("Panacan Relocation"), node("Sasa Ferry Port"));
                addPath(node("Sasa Ferry Port"), node("Agdao Public Market"));
                addPath(node("Agdao Public Market"), node("Claveria Transfer Stop"));
                addPath(node("Claveria Transfer Stop"), node("Bankerohan Market"));
                addPath(node("Bankerohan Market"), node("Matina Crossing / SM"));

                break;

            case "ROUTE_008":

                startNode = node("Buhangin Milan Jct");
                transferNode = node("Magallanes Transfer Stop");
                endNode = node("Ecoland Bus Terminal");

                addPath(node("Buhangin Milan Jct"), node("Davao City Hall / San Pedro"));
                addPath(node("Davao City Hall / San Pedro"), node("Magallanes Transfer Stop"));
                addPath(node("Magallanes Transfer Stop"), node("Bankerohan Market"));
                addPath(node("Bankerohan Market"), node("Ecoland Bus Terminal"));

                break;

            case "ROUTE_009":

                startNode = node("Roxas / Ateneo de Davao");
                endNode = node("Bunawan / Tibungco");

                addPath(node("Roxas / Ateneo de Davao"), node("Buhangin Milan Jct"));
                addPath(node("Buhangin Milan Jct"), node("Sasa Ferry Port"));
                addPath(node("Sasa Ferry Port"), node("Panacan Relocation"));
                addPath(node("Panacan Relocation"), node("Bunawan / Tibungco"));

                break;

            case "ROUTE_010":

                startNode = node("Ecoland Bus Terminal");
                transferNode = node("Panacan Relocation");
                endNode = node("Bunawan / Tibungco");

                addPath(node("Ecoland Bus Terminal"), node("Bankerohan Market"));
                addPath(node("Bankerohan Market"), node("Davao City Hall / San Pedro"));
                addPath(node("Davao City Hall / San Pedro"), node("Panacan Relocation"));
                addPath(node("Panacan Relocation"), node("Bunawan / Tibungco"));

                break;

            default:

                matchFallbackPath(route);

                break;
        }
    }

    private void matchFallbackPath(Route route) {

        String origin = safe(route.getOrigin()).toLowerCase();
        String destination = safe(route.getDestination()).toLowerCase();

        for (RouteNode n : nodes) {

            String nodeName = n.name.toLowerCase();

            if (startNode == null &&
                    origin.contains(firstWord(nodeName))) {
                startNode = n;
            }

            if (endNode == null &&
                    destination.contains(firstWord(nodeName))) {
                endNode = n;
            }
        }

        if (startNode != null && endNode != null) {
            addPath(startNode, endNode);
        }
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }

    private String firstWord(String value) {

        if (value == null || value.trim().isEmpty()) {
            return "";
        }

        return value.trim().split("\\s+")[0];
    }

    private void drawSelectedRoute() {

        removeRouteOverlays();

        if (selectedRoute == null || activePath.isEmpty()) {
            invalidate();
            return;
        }

        for (RouteConnection connection : activePath) {

            List<GeoPoint> points = new ArrayList<>();

            points.add(connection.from.position);
            points.add(connection.to.position);

            // White outline underneath the route line.
            Polyline outline = new Polyline(this);

            outline.setPoints(points);
            outline.getOutlinePaint().setColor(Color.WHITE);
            outline.getOutlinePaint().setStrokeWidth(dp(11));
            outline.getOutlinePaint().setStrokeCap(Paint.Cap.ROUND);
            outline.getOutlinePaint().setStrokeJoin(Paint.Join.ROUND);

            getOverlays().add(outline);
            routeOverlays.add(outline);

            // Main colored route line.
            Polyline line = new Polyline(this);

            line.setPoints(points);

            line.getOutlinePaint().setColor(
                    connection.isTransfer
                            ? TRANSFER_COLOR
                            : ROUTE_COLOR
            );

            line.getOutlinePaint().setStrokeWidth(dp(7));
            line.getOutlinePaint().setStrokeCap(Paint.Cap.ROUND);
            line.getOutlinePaint().setStrokeJoin(Paint.Join.ROUND);

            if (connection.isTransfer) {

                line.getOutlinePaint().setPathEffect(
                        new DashPathEffect(
                                new float[]{dp(12), dp(8)},
                                0
                        )
                );
            }

            line.setOnClickListener((polyline, mapView, eventPos) -> {

                if (listener != null && selectedRoute != null) {
                    listener.onRouteSelected(selectedRoute);
                }

                return true;
            });

            getOverlays().add(line);
            routeOverlays.add(line);
        }

        addRouteMarkers();

        invalidate();
    }

    private void addRouteMarkers() {

        for (RouteNode n : getActiveNodes()) {

            int color = ROUTE_COLOR;
            String title = n.name;

            if (n == startNode) {
                color = Color.rgb(22, 163, 74);
                title = "START: " + n.name;

            } else if (n == endNode) {
                color = Color.rgb(220, 53, 69);
                title = "DESTINATION: " + n.name;

            } else if (n == transferNode) {
                color = TRANSFER_COLOR;
                title = "TRANSFER: " + n.name;
            }

            Marker marker = new Marker(this);

            marker.setPosition(n.position);
            marker.setTitle(title);
            marker.setAnchor(
                    Marker.ANCHOR_CENTER,
                    Marker.ANCHOR_CENTER
            );

            marker.setIcon(createMarkerIcon(color));

            marker.setOnMarkerClickListener((clickedMarker, mapView) -> {

                if (listener != null && selectedRoute != null) {
                    listener.onRouteSelected(selectedRoute);
                }

                return true;
            });

            getOverlays().add(marker);
            routeOverlays.add(marker);
        }
    }

    private List<RouteNode> getActiveNodes() {

        List<RouteNode> result = new ArrayList<>();

        for (RouteConnection connection : activePath) {

            if (!result.contains(connection.from)) {
                result.add(connection.from);
            }

            if (!result.contains(connection.to)) {
                result.add(connection.to);
            }
        }

        return result;
    }

    private GradientDrawable createMarkerIcon(int color) {

        GradientDrawable drawable = new GradientDrawable();

        drawable.setShape(GradientDrawable.OVAL);
        drawable.setColor(color);
        drawable.setStroke(dp(3), Color.WHITE);
        drawable.setSize(dp(22), dp(22));

        return drawable;
    }

    private void removeRouteOverlays() {

        getOverlays().removeAll(routeOverlays);

        routeOverlays.clear();
    }

    public void fitSelectedRoute() {

        if (selectedRoute == null || activePath.isEmpty()) {
            return;
        }

        List<GeoPoint> points = new ArrayList<>();

        for (RouteConnection connection : activePath) {

            if (!points.contains(connection.from.position)) {
                points.add(connection.from.position);
            }

            if (!points.contains(connection.to.position)) {
                points.add(connection.to.position);
            }
        }

        if (points.isEmpty()) {
            return;
        }

        if (points.size() == 1) {

            getController().setCenter(points.get(0));
            getController().setZoom(15.0);

        } else {

            BoundingBox bounds = BoundingBox.fromGeoPoints(points);

            post(() -> zoomToBoundingBox(
                    bounds,
                    true,
                    dp(75)
            ));
        }
    }

    public void zoomIn() {
        getController().zoomIn();
    }

    public void zoomOut() {
        getController().zoomOut();
    }

    public void resetView() {

        selectedRoute = null;

        activePath.clear();

        startNode = null;
        endNode = null;
        transferNode = null;

        removeRouteOverlays();

        getController().setZoom(12.5);
        getController().setCenter(
                new GeoPoint(DAVAO_LAT, DAVAO_LON)
        );

        invalidate();
    }

    private int dp(float value) {

        return (int) (
                value * getResources()
                        .getDisplayMetrics().density
        );
    }

    private void matchAndNotify(RouteNode node) {

        if (currentRoutes == null || currentRoutes.isEmpty()) {
            return;
        }

        if (selectedRoute != null && listener != null) {
            listener.onRouteSelected(selectedRoute);
            return;
        }

        String nodeName = node.name.toLowerCase();

        for (Route route : currentRoutes) {

            String search = (
                    safe(route.getRouteName()) + " " +
                            safe(route.getSignboard()) + " " +
                            safe(route.getOrigin()) + " " +
                            safe(route.getDestination()) + " " +
                            safe(route.getBoardingPoint()) + " " +
                            safe(route.getDropOffPoint())
            ).toLowerCase();

            if (search.contains(nodeName)) {

                if (listener != null) {
                    listener.onRouteSelected(route);
                }

                return;
            }
        }
    }

    private static class RouteNode {

        final String name;
        final GeoPoint position;

        RouteNode(String name, GeoPoint position) {
            this.name = name;
            this.position = position;
        }
    }

    private static class RouteConnection {

        final RouteNode from;
        final RouteNode to;
        final boolean isTransfer;

        RouteConnection(
                RouteNode from,
                RouteNode to,
                boolean isTransfer) {

            this.from = from;
            this.to = to;
            this.isTransfer = isTransfer;
        }
    }

    private class AttributionOverlay extends Overlay {

        private final Paint backgroundPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

        AttributionOverlay() {

            backgroundPaint.setColor(0xCCFFFFFF);
            backgroundPaint.setStyle(Paint.Style.FILL);

            textPaint.setColor(Color.DKGRAY);
            textPaint.setTextSize(dp(11));
        }

        @Override
        public void draw(
                Canvas canvas,
                MapView mapView,
                boolean shadow) {

            if (shadow) {
                return;
            }

            String attribution =
                    "© Stadia Maps © OpenMapTiles © OpenStreetMap";

            float padding = dp(6);
            float textWidth = textPaint.measureText(attribution);

            float left = dp(8);
            float bottom = canvas.getHeight() - dp(8);

            RectF background = new RectF(
                    left,
                    bottom - dp(22),
                    left + textWidth + padding * 2,
                    bottom
            );

            canvas.drawRoundRect(
                    background,
                    dp(4),
                    dp(4),
                    backgroundPaint
            );

            canvas.drawText(
                    attribution,
                    left + padding,
                    bottom - dp(7),
                    textPaint
            );
        }
    }
}
