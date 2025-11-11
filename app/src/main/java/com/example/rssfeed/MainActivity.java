package com.example.rssfeed;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;

import org.w3c.dom.*;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import java.io.InputStream;
import java.net.URL;
import java.net.HttpURLConnection;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private RSSAdapter adapter;
    private List<RSSItem> rssList = new ArrayList<>();
    private static final String RSS_URL = "https://www.hindustantimes.com/feeds/rss/india-news/rssfeed.xml"; // Example RSS feed

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        recyclerView = findViewById(R.id.rssRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new RSSAdapter(this, rssList);
        recyclerView.setAdapter(adapter);

        new FetchFeedTask().execute(RSS_URL);
    }

    private class FetchFeedTask extends AsyncTask<String, Void, List<RSSItem>> {
        @Override
        protected List<RSSItem> doInBackground(String... strings) {
            String urlString = strings[0];
            List<RSSItem> items = new ArrayList<>();

            try {
                URL url = new URL(urlString);
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.connect();
                InputStream inputStream = connection.getInputStream();

                DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
                DocumentBuilder builder = factory.newDocumentBuilder();
                Document doc = builder.parse(inputStream);
                doc.getDocumentElement().normalize();

                NodeList nodeList = doc.getElementsByTagName("item");

                for (int i = 0; i < nodeList.getLength(); i++) {
                    Element element = (Element) nodeList.item(i);
                    String title = element.getElementsByTagName("title").item(0).getTextContent();
                    String link = element.getElementsByTagName("link").item(0).getTextContent();
                    String description = element.getElementsByTagName("description").item(0).getTextContent();
                    items.add(new RSSItem(title, link, description));
                }

                inputStream.close();
            } catch (Exception e) {
                Log.e("RSS", "Error: " + e.getMessage());
            }
            return items;
        }

        @Override
        protected void onPostExecute(List<RSSItem> rssItems) {
            rssList.clear();
            rssList.addAll(rssItems);
            adapter.notifyDataSetChanged();
        }
    }
}
