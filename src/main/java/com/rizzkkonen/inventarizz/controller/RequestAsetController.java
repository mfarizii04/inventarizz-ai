/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.rizzkkonen.inventarizz.controller;

import com.rizzkkonen.inventarizz.dao.RequestAsetDAO;
import com.rizzkkonen.inventarizz.model.RequestAset;
import java.util.List;

/**
 *
 * @author user
 */
public class RequestAsetController {
    
    private final RequestAsetDAO requestAsetDAO = new RequestAsetDAO();

    public List<RequestAset> getRequests(boolean isAdmin, int userId, String keyword, int offset, int limit) {
        return requestAsetDAO.getRequests(isAdmin, userId, keyword, offset, limit);
    }

    public long countRequests(boolean isAdmin, int userId, String keyword) {
        return requestAsetDAO.countRequests(isAdmin, userId, keyword);
    }

    public boolean saveRequest(RequestAset req) {
        return requestAsetDAO.saveRequest(req);
    }

    public boolean approveRequest(int requestId, String kodeAsetBaru, String lokasiPenempatan) {
        return requestAsetDAO.approveRequest(requestId, kodeAsetBaru, lokasiPenempatan);
    }

    public boolean rejectRequest(int requestId) {
        return requestAsetDAO.rejectRequest(requestId);
    }
    
}
