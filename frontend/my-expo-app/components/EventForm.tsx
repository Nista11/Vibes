import React, { useState } from 'react';
import { ScrollView, TextInput, View, Button, Text, StyleSheet } from 'react-native';

interface EventFormProps {
    onSubmit: (event: any) => void;
}

export const EventForm: React.FC<EventFormProps> = ({ onSubmit }) => {
    const [form, setForm] = useState({
        imageLink: '',
        name: '',
        description: '',
        locationName: '',
        locationAddress: '',
        duration: '',
        date: '',
        seats: '',
    });

    const handleChange = (field: string, value: string) => {
        setForm({ ...form, [field]: value });
    };

    const handleSubmit = () => {
        if (!form.name || !form.description || !form.date) return alert('Fill all required fields');

        onSubmit({
            imageLink: form.imageLink,
            name: form.name,
            description: form.description,
            locationName: form.locationName,
            duration: Number(form.duration),
            date: form.date,
            seats: Number(form.seats),
        });

    };

    return (
        <ScrollView style={styles.container}>
            {[
                { label: 'Image URL', key: 'imageLink' },
                { label: 'Name', key: 'name' },
                { label: 'Description', key: 'description' },
                { label: 'Location Name', key: 'locationName' },
                { label: 'Duration (min)', key: 'duration', keyboardType: 'numeric' },
                { label: 'Date (YYYY-MM-DD HH:MM)', key: 'date' },
                { label: 'Seats', key: 'seats', keyboardType: 'numeric' },
            ].map(({ label, key, keyboardType }) => (
                <TextInput
                    key={key}
                    style={styles.input}
                    placeholder={label}
                    value={form[key as keyof typeof form]}
                    onChangeText={(text) => handleChange(key, text)}
                />
            ))}
            <Button title="Create Event" onPress={handleSubmit} />
        </ScrollView>
    );
};

const styles = StyleSheet.create({
    container: { padding: 16 },
    input: {
        marginVertical: 8,
        borderWidth: 1,
        borderColor: '#ccc',
        borderRadius: 8,
        padding: 10,
    },
});
