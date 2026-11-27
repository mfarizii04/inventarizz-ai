/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.rizzkkonen.inventarizz.model;

import jakarta.persistence.*;
import java.sql.Timestamp;

/**
 *
 * @author user
 */
@Entity
@Table(name = "request_aset")
public class RequestAset {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "nama_barang", nullable = false)
    private String namaBarang;

    @Column(name = "kategori", nullable = false)
    private String kategori;

    @Column(name = "jumlah", nullable = false)
    private int jumlah;

    @Column(name = "alasan_kebutuhan", columnDefinition = "TEXT")
    private String alasanKebutuhan;

    @Column(name = "status", nullable = false)
    private String status; // PENDING, APPROVED, REJECTED

    @Column(name = "waktu_request")
    private Timestamp waktuRequest;

    public RequestAset() {}

    // Getter & Setter
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public String getNamaBarang() { return namaBarang; }
    public void setNamaBarang(String namaBarang) { this.namaBarang = namaBarang; }

    public String getKategori() { return kategori; }
    public void setKategori(String kategori) { this.kategori = kategori; }

    public int getJumlah() { return jumlah; }
    public void setJumlah(int jumlah) { this.jumlah = jumlah; }

    public String getAlasanKebutuhan() { return alasanKebutuhan; }
    public void setAlasanKebutuhan(String alasanKebutuhan) { this.alasanKebutuhan = alasanKebutuhan; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Timestamp getWaktuRequest() { return waktuRequest; }
    public void setWaktuRequest(Timestamp waktuRequest) { this.waktuRequest = waktuRequest; }
}