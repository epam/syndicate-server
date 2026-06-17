package team.syndicate.chef.service;

import io.maestro3.chef.service.IRegionProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import team.syndicate.dao.repository.IRegionDao;
import team.syndicate.entity.db.region.Region;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ChefRegionProvider implements IRegionProvider {
    private final IRegionDao regionDao;

    @Autowired
    public ChefRegionProvider(IRegionDao regionDao) {
        this.regionDao = regionDao;
    }

    @Override
    public List<String> findAll() {
        return regionDao.findAll().stream()
                .map(Region::getName)
                .collect(Collectors.toList());
    }

    @Override
    public String findById(String regionId) {
        Optional<Region> region = regionDao.findById(regionId);
        return region.map(Region::getName).orElse("");
    }
}
