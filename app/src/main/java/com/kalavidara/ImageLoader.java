package com.kalavidara;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.AsyncTask;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;

import java.io.InputStream;
import java.lang.ref.WeakReference;
import java.net.URL;

public class ImageLoader extends AsyncTask<String, Void, Bitmap> {

    private final WeakReference<ImageView> imageViewReference;
    private final WeakReference<ProgressBar> progressBarReference;

    public ImageLoader(ImageView imageView, ProgressBar progressBar) {
        this.imageViewReference = new WeakReference<>(imageView);
        this.progressBarReference = new WeakReference<>(progressBar);
    }

    @Override
    protected void onPreExecute() {
        ProgressBar progressBar = progressBarReference.get();
        if (progressBar != null) {
            progressBar.setVisibility(View.VISIBLE);
        }
    }

    @Override
    protected Bitmap doInBackground(String... strings) {
        try {
            InputStream inputStream = new URL(strings[0]).openStream();
            return BitmapFactory.decodeStream(inputStream);
        } catch (Exception ignored) {
            return null;
        }
    }

    @Override
    protected void onPostExecute(Bitmap bitmap) {
        ImageView imageView = imageViewReference.get();
        ProgressBar progressBar = progressBarReference.get();
        if (progressBar != null) {
            progressBar.setVisibility(View.GONE);
        }
        if (imageView == null) {
            return;
        }
        if (bitmap != null) {
            imageView.setImageBitmap(bitmap);
        } else {
            imageView.setImageResource(R.drawable.portfolio_placeholder);
        }
    }
}
