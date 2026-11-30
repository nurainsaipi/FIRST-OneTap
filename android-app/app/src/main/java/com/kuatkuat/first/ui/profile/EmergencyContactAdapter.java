package com.kuatkuat.first.ui.profile;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.kuatkuat.first.R;
import com.kuatkuat.first.data.model.EmergencyContact;

import java.util.ArrayList;
import java.util.List;

public class EmergencyContactAdapter extends RecyclerView.Adapter<EmergencyContactAdapter.ContactViewHolder> {

    public interface ContactActionListener {
        void onContactLongClick(EmergencyContact contact);
    }

    private final Context context;
    private final ContactActionListener listener;
    private final List<EmergencyContact> contactList = new ArrayList<>();

    public EmergencyContactAdapter(Context context, ContactActionListener listener) {
        this.context = context;
        this.listener = listener;
    }

    public void setContacts(List<EmergencyContact> contacts) {
        contactList.clear();
        if (contacts != null) {
            contactList.addAll(contacts);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ContactViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_emergency_contact, parent, false);
        return new ContactViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ContactViewHolder holder, int position) {
        EmergencyContact contact = contactList.get(position);
        holder.bind(contact);
    }

    @Override
    public int getItemCount() {
        return contactList.size();
    }

    class ContactViewHolder extends RecyclerView.ViewHolder {
        private final ImageView imgTypeIcon;
        private final TextView tvName;
        private final TextView tvRelationship;
        private final TextView tvPhone;
        private final TextView tvNote;
        private final View btnCall;

        public ContactViewHolder(@NonNull View itemView) {
            super(itemView);
            imgTypeIcon = itemView.findViewById(R.id.imgContactTypeIcon);
            tvName = itemView.findViewById(R.id.tvContactName);
            tvRelationship = itemView.findViewById(R.id.tvContactRelationship);
            tvPhone = itemView.findViewById(R.id.tvContactPhone);
            tvNote = itemView.findViewById(R.id.tvContactNote);
            btnCall = itemView.findViewById(R.id.btnContactCall);
        }

        public void bind(EmergencyContact contact) {
            tvName.setText(contact.getName());
            tvRelationship.setText(contact.getRelationship());
            tvPhone.setText(contact.getPhone());

            String rel = contact.getRelationship() != null ? contact.getRelationship().toLowerCase() : "";
            if (rel.contains("doctor") || rel.contains("care") || rel.contains("medic") || rel.contains("physician")) {
                imgTypeIcon.setImageResource(R.drawable.ic_medical_kit);
            } else {
                imgTypeIcon.setImageResource(R.drawable.ic_contact_card);
            }

            if (contact.getNote() != null && !contact.getNote().isEmpty()) {
                tvNote.setVisibility(View.VISIBLE);
                tvNote.setText(contact.getNote());
            } else if (contact.isPrimary()) {
                tvNote.setVisibility(View.VISIBLE);
                tvNote.setText("Primary Contact • Instant SMS & Audio Link");
            } else {
                tvNote.setVisibility(View.GONE);
            }

            // Call button action (Hard rule: NEVER auto-call, opens dialer with ACTION_DIAL)
            btnCall.setOnClickListener(v -> {
                String phone = contact.getPhone();
                if (phone != null && !phone.isEmpty()) {
                    Intent intent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + phone));
                    context.startActivity(intent);
                } else {
                    Toast.makeText(context, "No phone number available", Toast.LENGTH_SHORT).show();
                }
            });

            itemView.setOnLongClickListener(v -> {
                if (listener != null) {
                    listener.onContactLongClick(contact);
                    return true;
                }
                return false;
            });
        }
    }
}
