package com.example.petrolpump;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class SurveyAdapters extends RecyclerView.Adapter<SurveyAdapters.ViewHolder> {
    Context context;
    List<SurveyModel> dataList;
    private OnUploadClickListener uploadClickListener;

    public SurveyAdapters(Context context, List<SurveyModel> dataList) {
        this.context = context;
        this.dataList = dataList;
    }

    public interface OnUploadClickListener{
        void onUploadClick(SurveyModel user, int position);

    }
    public void setOnUploadClickListener(OnUploadClickListener listener) {
        this.uploadClickListener = listener;
    }
    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView userName, ownerName;
        ImageView userImage;
        Button uploadEntry;

        public ViewHolder(View itemView) {
            super(itemView);
            userName = itemView.findViewById(R.id.userName);
            userImage = itemView.findViewById(R.id.userImage);
            uploadEntry = itemView.findViewById(R.id.uploadEntry);
            ownerName= itemView.findViewById(R.id.ownerName);
        }
    }
    @Override
    public SurveyAdapters.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.survey_list, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(SurveyAdapters.ViewHolder holder, @SuppressLint("RecyclerView") int position) {
        SurveyModel user = dataList.get(position);
        holder.userName.setText(user.getName());
        SurveyModel owner=dataList.get(position);
        holder.ownerName.setText(owner.getOwnerName());

        Bitmap bitmap = BitmapFactory.decodeFile(user.getImagePath());
        if (bitmap != null) {
            holder.userImage.setImageBitmap(bitmap);
        } else {
            holder.userImage.setImageResource(R.drawable.user);
        }

        holder.uploadEntry.setOnClickListener(v -> {
            if (uploadClickListener != null) {
                uploadClickListener.onUploadClick(user, position);
            }
        });
    }
    @Override
    public int getItemCount() {
        return dataList.size();
    }

    public void removeItem(int position) {
        dataList.remove(position);
        notifyItemRemoved(position);
        notifyItemRangeChanged(position, dataList.size());

    }

}
