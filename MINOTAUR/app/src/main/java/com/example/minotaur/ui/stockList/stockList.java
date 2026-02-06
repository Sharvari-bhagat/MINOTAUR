package com.example.minotaur.ui.stockList;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.minotaur.R;

import org.json.JSONArray;
import org.json.JSONObject;

public class stockList extends Fragment {

    WebView webView;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View root = inflater.inflate(R.layout.fragment_stocklist, container, false);

        webView = root.findViewById(R.id.stockWebView);

        WebSettings webSettings = webView.getSettings();
        webSettings.setJavaScriptEnabled(true);

        webView.setWebViewClient(new WebViewClient());

        //  Pass context into WebAppInterface
        webView.addJavascriptInterface(new WebAppInterface(requireContext()), "AndroidInterface");

        // Load stock.html from assets
        webView.loadUrl("file:///android_asset/stock.html");

        return root;
    }


    public static class WebAppInterface {
        Context context;

        WebAppInterface(Context context) {
            this.context = context;
        }

        // Old support (still works if stock.html calls these)
        @android.webkit.JavascriptInterface
        public void onBuy(String symbol, String name, String price) {
            saveSimpleAction("Buy", symbol, name, price);
        }

        @android.webkit.JavascriptInterface
        public void onSell(String symbol, String name, String price) {
            saveSimpleAction("Sell", symbol, name, price);
        }

        // ✅ New method from trade.html
        @android.webkit.JavascriptInterface
        public void onConfirmTrade(String symbol, String name, double price,
                                   String action, int qty, String payment) {
            try {
                SharedPreferences prefs = context.getSharedPreferences("history", Context.MODE_PRIVATE);
                String oldData = prefs.getString("stock_history", "[]");
                JSONArray arr = new JSONArray(oldData);

                JSONObject obj = new JSONObject();
                obj.put("action", action);
                obj.put("symbol", symbol);
                obj.put("name", name);
                obj.put("price", price);
                obj.put("quantity", qty);
                obj.put("payment", payment);

                arr.put(obj);

                prefs.edit().putString("stock_history", arr.toString()).apply();

                Log.d("StockTrade", action + " " + qty + " x " + symbol);

                Toast.makeText(context,
                        action.toUpperCase() + " " + qty + " x " + name +
                                " (" + symbol + ") $" + price + " [" + payment + "]",
                        Toast.LENGTH_SHORT).show();

            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        // Helper for old buy/sell
        private void saveSimpleAction(String action, String symbol, String name, String price) {
            try {
                SharedPreferences prefs = context.getSharedPreferences("history", Context.MODE_PRIVATE);
                String oldData = prefs.getString("stock_history", "[]");
                JSONArray arr = new JSONArray(oldData);

                JSONObject obj = new JSONObject();
                obj.put("action", action);
                obj.put("symbol", symbol);
                obj.put("name", name);
                obj.put("price", price);

                arr.put(obj);

                prefs.edit().putString("stock_history", arr.toString()).apply();

                Log.d("StockAction", action + " " + symbol);

                Toast.makeText(context,
                        action + " " + name + " (" + symbol + ") $" + price,
                        Toast.LENGTH_SHORT).show();

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}
