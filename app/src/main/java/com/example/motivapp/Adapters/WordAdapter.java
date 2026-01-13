package com.example.motivapp.Adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.motivapp.Models.Word;
import com.example.motivapp.R;
import java.util.List;

public class WordAdapter extends RecyclerView.Adapter<WordAdapter.WordViewHolder> {

    private List<Word> wordList;

    public WordAdapter(List<Word> wordList) {
        this.wordList = wordList;
    }

    @NonNull
    @Override
    public WordViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_word, parent, false);
        return new WordViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull WordViewHolder holder, int position) {
        Word word = wordList.get(position);
        holder.tvWordText.setText(word.getText());
        holder.tvWordTranslation.setText(word.getTranslation());
        
        // Remove listener before setting state
        holder.cbWord.setOnCheckedChangeListener(null);
        holder.cbWord.setChecked(word.isChecked());

        // Handle CheckBox Click
        holder.cbWord.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                word.setChecked(isChecked);
            }
        });

        // Handle Item Click (toggle checkbox)
        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                holder.cbWord.toggle(); // This will trigger the listener above
            }
        });
    }

    @Override
    public int getItemCount() {
        return wordList.size();
    }

    public static class WordViewHolder extends RecyclerView.ViewHolder {
        CheckBox cbWord;
        TextView tvWordText, tvWordTranslation;

        public WordViewHolder(@NonNull View itemView) {
            super(itemView);
            cbWord = itemView.findViewById(R.id.cb_word);
            tvWordText = itemView.findViewById(R.id.tv_word_text);
            tvWordTranslation = itemView.findViewById(R.id.tv_word_translation);
        }
    }
}
