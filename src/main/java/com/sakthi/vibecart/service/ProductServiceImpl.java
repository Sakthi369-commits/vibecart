package com.sakthi.vibecart.service;

import com.sakthi.vibecart.exception.ApiException;
import com.sakthi.vibecart.exception.ResourceNotFoundException;
import com.sakthi.vibecart.model.Category;
import com.sakthi.vibecart.model.Product;
import com.sakthi.vibecart.payload.ProductDTO;
import com.sakthi.vibecart.payload.ProductResponse;
import com.sakthi.vibecart.repository.CategoryRepository;
import com.sakthi.vibecart.repository.ProductRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Service
public class ProductServiceImpl implements ProductService {
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final ModelMapper modelMapper;

    @Autowired
    private  FileService fileService;

    @Value("${project.image}")
    private String path;

    public ProductServiceImpl(CategoryRepository categoryRepository, ProductRepository productRepository, ModelMapper modelMapper) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
        this.modelMapper = modelMapper;
    }


    @Override
    public ProductDTO addProduct(ProductDTO productDTO, Long categoryId) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category","Category id",categoryId));
        List<Product> products = category.getProducts();
        for (Product product : products) {
            if(product.getProductName().equalsIgnoreCase(productDTO.getProductName())) {
                throw new ApiException("Product name already exists");
            }
        }
        Product product = modelMapper.map(productDTO, Product.class);
        product.setCategory(category);
        product.setProductImage("default.png");
        Double productPrice = product.getProductPrice();
        Double specialPrice = productPrice - ((product.getProductDiscount() * 0.01) * productPrice);
        product.setProductSpecialPrice(specialPrice);
        Product savedProduct = productRepository.save(product);
        return modelMapper.map(savedProduct, ProductDTO.class);
    }

    @Override
    public ProductResponse getAllProducts(Integer pageNumber, Integer pageSize, String sortBy, String sortOrder) {
        Sort sortByAndOrder = sortOrder.equalsIgnoreCase("ASC") ?
                Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageDetails = PageRequest.of(pageNumber, pageSize, sortByAndOrder);
        Page<Product> productPage = productRepository.findAll(pageDetails);
        List<Product> products = productPage.getContent();

        List<ProductDTO> productDTOS = products.stream()
                .map(product -> modelMapper.map(product,ProductDTO.class)).toList();
        ProductResponse productResponse = new ProductResponse();
        productResponse.setContent(productDTOS);
        productResponse.setPageNumber(productPage.getNumber());
        productResponse.setPageSize(productPage.getSize());
        productResponse.setTotalElements(productPage.getTotalElements());
        productResponse.setTotalPages(productPage.getTotalPages());
        productResponse.setLastPage(productPage.isLast());
        return productResponse;
    }

    @Override
    public ProductResponse getProductsByCategoryId(Long categoryId,Integer pageNumber,
                               Integer pageSize, String sortBy, String sortOrder) {
        Sort sortByAndOrder = sortOrder.equalsIgnoreCase("asc") ?
                Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageDetails = PageRequest.of(pageNumber,pageSize,sortByAndOrder);
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category","Category id",categoryId));
        Page<Product> productPage = productRepository.findProductByCategory(category,pageDetails);
        List<Product> products = productPage.getContent();
        if(products.isEmpty()){
            throw new ApiException("No product created till now");
        }
        List<ProductDTO> productDTOS = products.stream()
                .map(product -> modelMapper.map(product,ProductDTO.class)).toList();
        ProductResponse productResponse = new ProductResponse();
        productResponse.setContent(productDTOS);
        productResponse.setPageNumber(pageDetails.getPageNumber());
        productResponse.setPageSize(pageDetails.getPageSize());
        productResponse.setTotalElements(productPage.getTotalElements());
        productResponse.setTotalPages(productPage.getTotalPages());
        productResponse.setLastPage(productPage.isLast());
        return productResponse;
    }

    @Override
    public ProductResponse getProductsByKeyword(
            String keyword,Integer pageNumber, Integer pageSize, String sortBy, String sortOrder) {
        Sort sortByAndOrder = sortOrder.equalsIgnoreCase("asc") ?
                Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageDetails = PageRequest.of(pageNumber,pageSize,sortByAndOrder);
        Page<Product> productPage = productRepository.findByProductNameLikeIgnoreCase(keyword,pageDetails);
        List<Product> products = productPage.getContent();
        if(products.isEmpty()){
            throw new ApiException("No product created till now");
        }
        List<ProductDTO> productDTOS = products.stream()
                .map(product -> modelMapper.map(product,ProductDTO.class)).toList();
        ProductResponse productResponse = new ProductResponse();
        productResponse.setContent(productDTOS);
        productResponse.setPageNumber(pageDetails.getPageNumber());
        productResponse.setPageSize(pageDetails.getPageSize());
        productResponse.setTotalElements(productPage.getTotalElements());
        productResponse.setTotalPages(productPage.getTotalPages());
        productResponse.setLastPage(productPage.isLast());
        return productResponse;
    }

    @Override
    public ProductDTO updateProduct(Long productId, ProductDTO productDTO) {
        Product existingProduct = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product","Product id",productId));

        Product product = modelMapper.map(productDTO, Product.class);

        existingProduct.setProductName(product.getProductName());
        existingProduct.setProductPrice(product.getProductPrice());
        existingProduct.setProductSpecialPrice(product.getProductSpecialPrice());
        existingProduct.setProductDiscount(product.getProductDiscount());
        existingProduct.setProductDescription(product.getProductDescription());
        existingProduct.setProductQuantity(product.getProductQuantity());

//        existingProduct.setCategory(product.getCategory());

        Product savedProduct = productRepository.save(existingProduct);

        return modelMapper.map(savedProduct,ProductDTO.class);


    }

    @Override
    public ProductDTO deleteProduct(Long productId) {
        Product exisitingProduct = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product","Product id",productId));
        productRepository.delete(exisitingProduct);

        return modelMapper.map(exisitingProduct,ProductDTO.class);
    }

    @Override
    public ProductDTO updateProductImage(Long productid, MultipartFile image) throws IOException {
        //Get product from db
        Product existingProduct = productRepository.findById(productid)
                .orElseThrow(() -> new ResourceNotFoundException("Product","Product id",productid));
        //Upload image to server and get filename of uploaded image
        String fileName = fileService.uploadImage(path,image);

        //Update the filename(name of image) to the product
        existingProduct.setProductImage(fileName);

        //Save updated product
        Product savedProduct = productRepository.save(existingProduct);

        //return DTO
        return modelMapper.map(savedProduct,ProductDTO.class);
    }

}
